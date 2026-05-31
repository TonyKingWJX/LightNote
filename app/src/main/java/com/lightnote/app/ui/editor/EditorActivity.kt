package com.lightnote.app.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.lightnote.app.LightNoteApp
import com.lightnote.app.R
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.data.local.entity.Tag
import com.lightnote.app.utils.BiometricAuthManager
import com.lightnote.app.utils.toDateString
import com.lightnote.app.utils.toShortDateString
import kotlinx.coroutines.launch

class EditorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_NEW_NOTE = "extra_new_note"
        private const val REQUEST_IMAGE_PICK = 100
        private const val REQUEST_IMAGE_CAPTURE = 101
    }

    // Views
    private lateinit var toolbar: com.google.android.material.appbar.MaterialToolbar
    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var tvDateInfo: TextView
    private lateinit var tvWordCount: TextView
    private lateinit var tvMarkdownPreview: TextView
    private lateinit var btnFavorite: ImageView
    private lateinit var btnPin: ImageView
    private lateinit var btnMore: ImageView
    private lateinit var editorTagsChipGroup: ChipGroup
    private lateinit var tagsScroll: HorizontalScrollView
    private lateinit var imageContainer: LinearLayout

    // Formatting buttons
    private lateinit var btnBold: ImageView
    private lateinit var btnItalic: ImageView
    private lateinit var btnStrikethrough: ImageView
    private lateinit var btnHeading: ImageView
    private lateinit var btnList: ImageView
    private lateinit var btnQuote: ImageView
    private lateinit var btnImage: ImageView
    private lateinit var btnPreview: ImageView

    // Bottom toolbar
    private lateinit var editorToolbarBottom: MaterialCardView

    private lateinit var viewModel: EditorViewModel
    private var noteId: Long = -1L
    private var currentNote: Note? = null
    private var isPreviewMode = false
    private var hasUnsavedChanges = false
    private var isNoteLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme color
        setTheme(com.lightnote.app.ui.main.ThemeColorHelper.getThemeRes(
            com.lightnote.app.utils.PrefsManager(this).themeColorIndex
        ))

        com.lightnote.app.utils.EdgeToEdgeHelper.applyImmersive(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L)

        initViews()

        // 沉浸式

        com.lightnote.app.utils.EdgeToEdgeHelper.applyTopInset(toolbar)
        com.lightnote.app.utils.EdgeToEdgeHelper.applyBottomBarInset(editorToolbarBottom)
        setupToolbar()
        setupNoteTypeChip()
        setupFormattingTools()
        setupViewModel()
        setupTextWatchers()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.editorToolbar)
        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        tvDateInfo = findViewById(R.id.tvDateInfo)
        tvWordCount = findViewById(R.id.tvWordCount)
        tvMarkdownPreview = findViewById(R.id.tvMarkdownPreview)
        btnFavorite = findViewById(R.id.btnFavorite)
        btnPin = findViewById(R.id.btnPin)
        btnMore = findViewById(R.id.btnMore)
        editorTagsChipGroup = findViewById(R.id.editorTagsChipGroup)
        tagsScroll = findViewById(R.id.tagsScroll)
        imageContainer = findViewById(R.id.imageContainer)

        btnBold = findViewById(R.id.btnBold)
        btnItalic = findViewById(R.id.btnItalic)
        btnStrikethrough = findViewById(R.id.btnStrikethrough)
        btnHeading = findViewById(R.id.btnHeading)
        btnList = findViewById(R.id.btnList)
        btnQuote = findViewById(R.id.btnQuote)
        btnImage = findViewById(R.id.btnImage)
        btnPreview = findViewById(R.id.btnPreview)

        editorToolbarBottom = findViewById(R.id.editorToolbarBottom)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.title = null
        toolbar.setNavigationOnClickListener { handleBack() }
    }

    private fun setupFormattingTools() {
        btnBold.setOnClickListener { insertMarkdownFormat("**", "**") }
        btnItalic.setOnClickListener { insertMarkdownFormat("*", "*") }
        btnStrikethrough.setOnClickListener { insertMarkdownFormat("~~", "~~") }
        btnHeading.setOnClickListener { insertMarkdownPrefix("# ") }
        btnList.setOnClickListener { insertMarkdownPrefix("- ") }
        btnQuote.setOnClickListener { insertMarkdownPrefix("> ") }
        btnImage.setOnClickListener { showImagePicker() }
        btnPreview.setOnClickListener { togglePreview() }

        btnFavorite.setOnClickListener { toggleFavorite() }
        btnPin.setOnClickListener { togglePin() }
        btnMore.setOnClickListener { showMoreOptions() }
    }

    private fun setupViewModel() {
        val app = application as LightNoteApp
        val factory = EditorViewModelFactory(app.noteRepository, app.tagRepository)
        viewModel = ViewModelProvider(this, factory)[EditorViewModel::class.java]

        if (noteId != -1L) {
            viewModel.loadNote(noteId)
        }

        // Observe note — only populate ONCE to avoid cursor jump
        viewModel.currentNote.observe(this) { note ->
            note?.let {
                currentNote = it
                if (!isNoteLoaded) {
                    populateNote(it)
                    isNoteLoaded = true
                }
            }
        }

        // Observe tags
        viewModel.allTags.observe(this) { tags ->
            updateTagChips(tags)
        }

        // Observe current note tags
        viewModel.noteTags.observe(this) { tags ->
            updateEditorTags(tags)
        }
    }

    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                hasUnsavedChanges = true
                autoSave()
            }
        }
        etTitle.addTextChangedListener(textWatcher)
        etContent.addTextChangedListener(textWatcher)
    }

    // ========== Populate Note ==========

    private fun populateNote(note: Note) {
        etTitle.setText(note.title)
        etContent.setText(note.content)

        // Date info - show just update time
        tvDateInfo.text = note.updatedAt.toShortDateString()

        // Word count
        updateWordCount()

        // Favorite icon
        updateFavoriteIcon(note.isFavorite)

        // Pin icon
        updatePinIcon(note.isPinned)

        // Load note tags
        if (note.tagIds.isNotBlank()) {
            viewModel.loadNoteTags(note.tagIds)
        }
    }

    private fun updateWordCount() {
        val title = etTitle.text.toString()
        val content = etContent.text.toString()
        val count = countWords(title + " " + content)
        tvWordCount.text = "${count}字"
    }

    private fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        val chineseCharCount = trimmed.count { it in '一'..'鿿' }
        val englishText = trimmed.replace(Regex("[一-鿿]"), " ")
        val englishWordCount = englishText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
        return chineseCharCount + englishWordCount
    }

    // ========== Tag Management ==========

    private fun updateEditorTags(tags: List<Tag>) {
        editorTagsChipGroup.removeAllViews()
        if (tags.isEmpty()) {
            tagsScroll.visibility = View.GONE
            return
        }
        tagsScroll.visibility = View.VISIBLE

        tags.forEach { tag ->
            val chip = Chip(this).apply {
                text = tag.name
                isCloseIconVisible = true
                setOnCloseIconClickListener {
                    viewModel.removeTagFromCurrentNote(tag.id)
                }
            }
            editorTagsChipGroup.addView(chip)
        }
    }

    private fun updateTagChips(tags: List<Tag>) {
        // Used in tag picker bottom sheet
    }

    // ========== Note Type ==========
    private val noteTypes = listOf("笔记", "日记", "待办", "备忘", "想法")
    private var currentNoteType = "笔记"

    private fun setupNoteTypeChip() {
        val chip = findViewById<com.google.android.material.chip.Chip>(R.id.chipNoteType)
        chip.setOnClickListener {
            com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("笔记类型")
                .setItems(noteTypes.toTypedArray()) { _, which ->
                    currentNoteType = noteTypes[which]
                    chip.text = currentNoteType
                    hasUnsavedChanges = true
                }
                .show()
        }
    }

    // ========== Formatting ==========

    private fun insertMarkdownFormat(before: String, after: String) {
        val start = etContent.selectionStart
        val end = etContent.selectionEnd
        val text = etContent.text

        if (start != end) {
            // Wrap selected text
            val selected = text.substring(start, end)
            text.replace(start, end, "$before$selected$after")
            etContent.setSelection(start + before.length + selected.length + after.length)
        } else {
            // Insert format markers
            text.insert(start, "$before$after")
            etContent.setSelection(start + before.length)
        }
    }

    private fun insertMarkdownPrefix(prefix: String) {
        val start = etContent.selectionStart
        val text = etContent.text

        // Find line start
        val lineStart = text.lastIndexOf('\n', start - 1) + 1
        text.insert(lineStart, prefix)
        etContent.setSelection(start + prefix.length)
    }

    private fun togglePreview() {
        isPreviewMode = !isPreviewMode
        if (isPreviewMode) {
            // Show preview
            etContent.visibility = View.GONE
            tvMarkdownPreview.visibility = View.VISIBLE
            tvMarkdownPreview.text = etContent.text.toString()
            btnPreview.setImageResource(R.drawable.ic_preview)
            editorToolbarBottom.visibility = View.GONE
            btnPreview.alpha = 1f
        } else {
            // Show editor
            etContent.visibility = View.VISIBLE
            tvMarkdownPreview.visibility = View.GONE
            editorToolbarBottom.visibility = View.VISIBLE
            btnPreview.alpha = 0.6f
        }
    }

    // ========== Actions ==========

    private fun toggleFavorite() {
        currentNote?.let { note ->
            val newState = !note.isFavorite
            viewModel.toggleFavorite(note.id, newState)
            updateFavoriteIcon(newState)
            currentNote = note.copy(isFavorite = newState)

            val msg = if (newState) "已收藏" else "已取消收藏"
            Snackbar.make(etContent, msg, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun togglePin() {
        currentNote?.let { note ->
            val newState = !note.isPinned
            viewModel.togglePin(note.id, newState)
            updatePinIcon(newState)
            currentNote = note.copy(isPinned = newState)

            val msg = if (newState) "已置顶" else "已取消置顶"
            Snackbar.make(etContent, msg, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_favorite
            else R.drawable.ic_favorite_outline
        )
    }

    private fun updatePinIcon(isPinned: Boolean) {
        btnPin.alpha = if (isPinned) 1f else 0.4f
    }

    private fun showMoreOptions() {
        val bottomSheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_more, null)

        view.findViewById<LinearLayout>(R.id.optionShare).setOnClickListener {
            shareNote()
            bottomSheet.dismiss()
        }
        view.findViewById<LinearLayout>(R.id.optionCopy).setOnClickListener {
            copyNote()
            bottomSheet.dismiss()
        }
        view.findViewById<LinearLayout>(R.id.optionTags).setOnClickListener {
            showTagPicker()
            bottomSheet.dismiss()
        }
        view.findViewById<LinearLayout>(R.id.optionDelete).setOnClickListener {
            confirmDelete()
            bottomSheet.dismiss()
        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
    }

    private fun showTagPicker() {
        val bottomSheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_tags, null)

        val flexbox = view.findViewById<com.google.android.flexbox.FlexboxLayout>(R.id.tagPickerFlexbox)

        viewModel.allTags.value?.forEach { tag ->
            val chip = Chip(this).apply {
                text = tag.name
                isCheckable = true
                val currentTagIds = currentNote?.tagIds ?: ""
                isChecked = currentTagIds.contains(tag.id.toString())

                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewModel.addTagToCurrentNote(tag.id)
                    } else {
                        viewModel.removeTagFromCurrentNote(tag.id)
                    }
                }
            }
            flexbox.addView(chip)
        }

        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddTag).setOnClickListener {
            showAddTagDialog()
            bottomSheet.dismiss()
        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
    }

    private fun showAddTagDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_tag, null)
        val etTagName = dialogView.findViewById<EditText>(R.id.etTagName)
        val colorContainer = dialogView.findViewById<LinearLayout>(R.id.tagColorContainer)

        // Add color dots
        var selectedColorIndex = 0
        Tag.TAG_COLORS.forEachIndexed { index, color ->
            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(40, 40).apply {
                    marginEnd = 12
                }
                background = getDrawable(R.drawable.bg_tag_color_dot)
                background.setTint(android.graphics.Color.parseColor(color))
                if (index == 0) {
                    elevation = 8f
                }
                setOnClickListener {
                    selectedColorIndex = index
                    // Update selection
                    for (i in 0 until colorContainer.childCount) {
                        colorContainer.getChildAt(i).elevation = 0f
                    }
                    elevation = 8f
                }
            }
            colorContainer.addView(dot)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("新建标签")
            .setView(dialogView)
            .setPositiveButton("创建") { _, _ ->
                val name = etTagName.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.createTag(name, selectedColorIndex)
                    Snackbar.make(etContent, "标签已创建", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showImagePicker() {
        val options = arrayOf("从相册选择", "拍照")
        MaterialAlertDialogBuilder(this)
            .setTitle("添加图片")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        // Open gallery
                        val intent = Intent(Intent.ACTION_PICK).apply {
                            type = "image/*"
                        }
                        startActivityForResult(intent, REQUEST_IMAGE_PICK)
                    }
                    1 -> {
                        // Open camera
                        val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
                        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
                    }
                }
            }
            .show()
    }

    private fun shareNote() {
        val title = etTitle.text.toString()
        val content = etContent.text.toString()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, if (title.isBlank()) "无标题笔记" else title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$content")
        }
        startActivity(Intent.createChooser(shareIntent, "分享笔记"))
    }

    private fun copyNote() {
        val title = etTitle.text.toString()
        val content = etContent.text.toString()
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("note", "$title\n\n$content")
        clipboard.setPrimaryClip(clip)
        Snackbar.make(etContent, "已复制到剪贴板", Snackbar.LENGTH_SHORT).show()
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(this)
            .setTitle("删除笔记")
            .setMessage("确定要将此笔记移至回收站吗？")
            .setPositiveButton("删除") { _, _ ->
                currentNote?.let {
                    viewModel.moveToTrash(it.id)
                    finish()
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    // ========== Auto Save ==========

    private val autoSaveHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val autoSaveRunnable = Runnable { saveNote() }

    private fun autoSave() {
        autoSaveHandler.removeCallbacks(autoSaveRunnable)
        autoSaveHandler.postDelayed(autoSaveRunnable, 1500) // Save after 1.5s of inactivity
    }

    private fun saveNote() {
        val title = etTitle.text.toString()
        val content = etContent.text.toString()

        if (title.isBlank() && content.isBlank()) return

        if (noteId == -1L) {
            // Create new note
            lifecycleScope.launch {
                val newNote = Note(title = title, content = content)
                noteId = viewModel.insertNote(newNote)
                currentNote = newNote.copy(id = noteId)
            }
        } else {
            // Update existing
            currentNote?.let {
                viewModel.updateNote(it.copy(
                    title = title,
                    content = content
                ))
            }
        }
        hasUnsavedChanges = false
    }

    // ========== Back Handling ==========

    private fun handleBack() {
        if (hasUnsavedChanges) {
            saveNote()
        }
        finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    override fun onBackPressed() {
        handleBack()
    }

    override fun onPause() {
        super.onPause()
        if (hasUnsavedChanges) {
            saveNote()
        }
    }

}
