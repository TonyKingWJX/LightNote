package com.lightnote.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.lightnote.app.LightNoteApp
import com.lightnote.app.R
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.ui.adapter.NoteAdapter
import com.lightnote.app.ui.editor.EditorActivity
import com.lightnote.app.ui.main.SettingsActivity
import com.lightnote.app.ui.tags.TagsActivity
import com.lightnote.app.utils.PrefsManager
import com.lightnote.app.utils.fadeIn
import com.lightnote.app.utils.fadeOut
import com.lightnote.app.utils.popIn

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: MaterialToolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var fabNewNote: FloatingActionButton
    private lateinit var searchEditText: EditText
    private lateinit var searchClearBtn: ImageView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var filterChipGroup: ChipGroup
    private lateinit var chipAllNotes: Chip
    private lateinit var chipFavorites: Chip

    private lateinit var noteAdapter: NoteAdapter
    private val settingsLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            recreate()
        }
    }
    private lateinit var viewModel: MainViewModel
    private lateinit var prefsManager: PrefsManager

    private var isGridView = false
    private var currentFilter = Filter.ALL

    enum class Filter { ALL, FAVORITES }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme color
        setTheme(com.lightnote.app.ui.main.ThemeColorHelper.getThemeRes(
            PrefsManager(this).themeColorIndex
        ))

        com.lightnote.app.utils.EdgeToEdgeHelper.applyImmersive(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 沉浸式状态栏 + 手势条

        prefsManager = PrefsManager(this)
        isGridView = prefsManager.isGridView

        initViews()
        setupToolbar()
        setupRecyclerView()
        setupSearch()
        setupFilterChips()
        setupFAB()
        setupDrawer()
        setupViewModel()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)
        toolbar = findViewById(R.id.toolbar)
        recyclerView = findViewById(R.id.notesRecyclerView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        fabNewNote = findViewById(R.id.fabNewNote)
        searchEditText = findViewById(R.id.searchEditText)
        searchClearBtn = findViewById(R.id.searchClearBtn)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        filterChipGroup = findViewById(R.id.filterChipGroup)
        chipAllNotes = findViewById(R.id.chipAllNotes)
        chipFavorites = findViewById(R.id.chipFavorites)
    }

    private fun setupToolbar() {
        com.lightnote.app.utils.EdgeToEdgeHelper.applyTopInset(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.title = null
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onItemClick = { note -> openNoteEditor(note) },
            onItemLongClick = { note -> showNoteOptions(note) },
            onFavoriteClick = { note -> toggleFavorite(note) }
        )

        updateLayoutManager()
        recyclerView.adapter = noteAdapter
        com.lightnote.app.utils.EdgeToEdgeHelper.applyBottomInset(recyclerView)

        // RecyclerView 底部避开手势条

        // SwipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener {
            swipeRefreshLayout.isRefreshing = false
        }

        // Item touch helper for swipe-to-delete
        val swipeCallback = object : androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(
            0, androidx.recyclerview.widget.ItemTouchHelper.LEFT or
               androidx.recyclerview.widget.ItemTouchHelper.RIGHT
        ) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder,
                               target: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val note = noteAdapter.currentList[position]
                moveToTrash(note, position)
            }

            override fun onChildDraw(
                c: android.graphics.Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val alpha = 1f - Math.abs(dX) / itemView.width
                itemView.alpha = alpha

                // Add red background when swiping
                if (Math.abs(dX) > 0) {
                    val bg = android.graphics.drawable.ColorDrawable(
                        getColor(R.color.tag_red)
                    )
                    bg.setBounds(
                        if (dX > 0) 0 else itemView.right + dX.toInt(),
                        itemView.top,
                        if (dX > 0) dX.toInt() else itemView.right,
                        itemView.bottom
                    )
                    bg.draw(c)
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        val itemTouchHelper = androidx.recyclerview.widget.ItemTouchHelper(swipeCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    private fun updateLayoutManager() {
        recyclerView.layoutManager = if (isGridView) {
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL).apply {
                gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
            }
        } else {
            LinearLayoutManager(this)
        }
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                searchClearBtn.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                viewModel.searchNotes(query)
            }
        })

        searchClearBtn.setOnClickListener {
            searchEditText.text.clear()
            searchClearBtn.visibility = View.GONE
        }
    }

    private fun setupFilterChips() {
        chipAllNotes.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                currentFilter = Filter.ALL
                viewModel.setFilter(Filter.ALL)
            }
        }

        chipFavorites.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                currentFilter = Filter.FAVORITES
                viewModel.setFilter(Filter.FAVORITES)
            }
        }
    }

    private fun setupFAB() {
                com.lightnote.app.utils.EdgeToEdgeHelper.applyFabInset(fabNewNote)
        fabNewNote.setOnClickListener {
            fabNewNote.popIn()
            val intent = Intent(this, EditorActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun setupDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.app_name, R.string.app_name
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navView.setNavigationItemSelectedListener(this)
    }

    private fun setupViewModel() {
        val app = application as LightNoteApp
        val factory = MainViewModelFactory(app.noteRepository, app.tagRepository)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        // Observe notes
        viewModel.notes.observe(this) { notes ->
            noteAdapter.submitList(notes)
            emptyStateLayout.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
        }

        // Observe note count for nav header
        viewModel.noteCount.observe(this) { count ->
            val headerView = navView.getHeaderView(0)
            headerView.findViewById<TextView>(R.id.tvNoteCount)?.text = "$count 篇笔记"
        }

        // Observe total word count
        viewModel.totalWordCount.observe(this) { count ->
            val headerView = navView.getHeaderView(0)
            headerView.findViewById<TextView>(R.id.tvWordTotal)?.text = "${count ?: 0} 字"
        }
    }

    // ========== Navigation ==========

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_all_notes -> {
                chipAllNotes.isChecked = true
                viewModel.setFilter(Filter.ALL)
            }
            R.id.nav_favorites -> {
                chipFavorites.isChecked = true
                viewModel.setFilter(Filter.FAVORITES)
            }
            R.id.nav_tags -> {
                startActivity(Intent(this, TagsActivity::class.java))
            }
            R.id.nav_grid_view -> {
                toggleViewMode()
            }
            R.id.nav_sort -> {
                showSortOptions()
            }
            R.id.nav_settings -> {
                settingsLauncher.launch(Intent(this, SettingsActivity::class.java))
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    // ========== Actions ==========

    private fun openNoteEditor(note: Note) {
        if (note.isLocked) {
            // Request authentication before opening
            authenticateAndOpen(note)
            return
        }
        val intent = Intent(this, EditorActivity::class.java).apply {
            putExtra(EditorActivity.EXTRA_NOTE_ID, note.id)
        }
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    private fun authenticateAndOpen(note: Note) {
        val biometricManager = com.lightnote.app.utils.BiometricAuthManager(this)
        if (biometricManager.canAuthenticate()) {
            biometricManager.authenticate(object : com.lightnote.app.utils.BiometricAuthManager.AuthCallback {
                override fun onAuthSuccess() {
                    val intent = Intent(this@MainActivity, EditorActivity::class.java).apply {
                        putExtra(EditorActivity.EXTRA_NOTE_ID, note.id)
                    }
                    startActivity(intent)
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                }
                override fun onAuthFailed(reason: String) {
                    Snackbar.make(recyclerView, reason, Snackbar.LENGTH_SHORT).show()
                }
                override fun onAuthError(code: Int, message: String) {
                    Snackbar.make(recyclerView, message, Snackbar.LENGTH_SHORT).show()
                }
            })
        } else {
            Snackbar.make(recyclerView, "设备不支持生物识别", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun showNoteOptions(note: Note) {
        val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_more, null)

        view.findViewById<LinearLayout>(R.id.optionShare).setOnClickListener {
            shareNote(note)
            bottomSheet.dismiss()
        }
        view.findViewById<LinearLayout>(R.id.optionCopy).setOnClickListener {
            copyNote(note)
            bottomSheet.dismiss()
        }
        view.findViewById<LinearLayout>(R.id.optionTags).setOnClickListener {
            openNoteEditor(note)
            bottomSheet.dismiss()
        }
        view.findViewById<LinearLayout>(R.id.optionDelete).setOnClickListener {
            moveToTrash(note, -1)
            bottomSheet.dismiss()
        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
    }

    private fun toggleFavorite(note: Note) {
        viewModel.toggleFavorite(note.id, !note.isFavorite)
        val msg = if (note.isFavorite) "已取消收藏" else "已收藏"
        Snackbar.make(recyclerView, msg, Snackbar.LENGTH_SHORT)
            .setAction("撤销") {
                viewModel.toggleFavorite(note.id, note.isFavorite)
            }
            .show()
    }

    private fun moveToTrash(note: Note, position: Int) {
        viewModel.moveToTrash(note.id)
        Snackbar.make(recyclerView, "已移至回收站", Snackbar.LENGTH_LONG)
            .setAction("撤销") {
                viewModel.restoreFromTrash(note.id)
            }
            .show()
    }

    private fun shareNote(note: Note) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, note.displayTitle)
            putExtra(Intent.EXTRA_TEXT, "${note.displayTitle}\n\n${note.content}")
        }
        startActivity(Intent.createChooser(shareIntent, "分享笔记"))
    }

    private fun copyNote(note: Note) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("note", "${note.displayTitle}\n\n${note.content}")
        clipboard.setPrimaryClip(clip)
        Snackbar.make(recyclerView, "已复制到剪贴板", Snackbar.LENGTH_SHORT).show()
    }

    private fun toggleViewMode() {
        isGridView = !isGridView
        prefsManager.isGridView = isGridView
        updateLayoutManager()

        val menuItem = navView.menu.findItem(R.id.nav_grid_view)
        menuItem.title = if (isGridView) "列表视图" else "网格视图"

        Snackbar.make(
            recyclerView,
            if (isGridView) "网格视图" else "列表视图",
            Snackbar.LENGTH_SHORT
        ).show()
    }

    private fun showSortOptions() {
        val options = arrayOf("按日期（最新）", "按日期（最早）", "按标题（A-Z）", "按标题（Z-A）")
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("排序方式")
            .setItems(options) { _, which ->
                viewModel.setSortMode(which)
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning from editor
        viewModel.refreshNotes()
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
