package com.lightnote.app.ui.tags

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.lightnote.app.LightNoteApp
import com.lightnote.app.R
import com.lightnote.app.data.local.entity.Tag

class TagsActivity : AppCompatActivity() {

    private lateinit var toolbar: com.google.android.material.appbar.MaterialToolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddTag: FloatingActionButton
    private lateinit var viewModel: TagsViewModel
    private lateinit var tagAdapter: TagAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme color
        setTheme(com.lightnote.app.ui.main.ThemeColorHelper.getThemeRes(
            com.lightnote.app.utils.PrefsManager(this).themeColorIndex
        ))

        com.lightnote.app.utils.EdgeToEdgeHelper.applyImmersive(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tags)

        toolbar = findViewById(R.id.tagsToolbar)
        recyclerView = findViewById(R.id.tagsRecyclerView)
        fabAddTag = findViewById(R.id.fabAddTag)

                // 沉浸式

        com.lightnote.app.utils.EdgeToEdgeHelper.applyTopInset(toolbar)
        com.lightnote.app.utils.EdgeToEdgeHelper.applyBottomInset(recyclerView, extraDp = 72)
        com.lightnote.app.utils.EdgeToEdgeHelper.applyFabInset(fabAddTag)
        setupToolbar()
        setupRecyclerView()
        setupViewModel()
        setupFAB()
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    private fun setupRecyclerView() {
        tagAdapter = TagAdapter(
            onDeleteClick = { tag -> confirmDeleteTag(tag) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = tagAdapter
    }

    private fun setupViewModel() {
        val app = application as LightNoteApp
        val factory = TagsViewModelFactory(app.tagRepository)
        viewModel = ViewModelProvider(this, factory)[TagsViewModel::class.java]

        viewModel.allTags.observe(this) { tags ->
            tagAdapter.submitList(tags)
        }
    }

    private fun setupFAB() {
        fabAddTag.setOnClickListener {
            showAddTagDialog()
        }
    }

    private fun showAddTagDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_tag, null)
        val etTagName = dialogView.findViewById<EditText>(R.id.etTagName)
        val colorContainer = dialogView.findViewById<LinearLayout>(R.id.tagColorContainer)

        var selectedColorIndex = 0
        Tag.TAG_COLORS.forEachIndexed { index, color ->
            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(40, 40).apply {
                    marginEnd = 12
                }
                background = getDrawable(R.drawable.bg_tag_color_dot)
                background.setTint(android.graphics.Color.parseColor(color))
                if (index == 0) elevation = 8f
                setOnClickListener {
                    selectedColorIndex = index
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
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun confirmDeleteTag(tag: Tag) {
        MaterialAlertDialogBuilder(this)
            .setTitle("删除标签")
            .setMessage("确定删除标签「${tag.name}」？")
            .setPositiveButton("删除") { _, _ ->
                viewModel.deleteTag(tag)
                Snackbar.make(recyclerView, "标签已删除", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
