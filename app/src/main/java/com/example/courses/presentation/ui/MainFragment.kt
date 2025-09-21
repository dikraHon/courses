package com.example.courses.presentation.ui

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.courses.R
import com.example.courses.di.CoursesApp
import com.example.courses.presentation.adapter.CoursesAdapter
import com.example.courses.presentation.vm.CoursesViewModel
import com.example.courses.presentation.vm.PublishDateSortDirection
import com.example.courses.presentation.vm.SortType
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class MainFragment : Fragment() {
    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory
    private val viewModel: CoursesViewModel by activityViewModels { viewModelFactory }
    private lateinit var coursesAdapter: CoursesAdapter
    private var recyclerView: RecyclerView? = null
    private var progressBar: ProgressBar? = null
    private var editTextSearch: TextInputEditText? = null
    private var buttonFilter: ImageButton? = null
    private var layoutPublishDateSort: LinearLayout? = null
    private var textViewPublishDateSortLabel: TextView? = null
    private var imageViewPublishDateSortIcon: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity().application as CoursesApp).appComponent.inject(this)
        coursesAdapter = CoursesAdapter(
            context = requireContext(),
            viewModel = viewModel,
            navigateToDetail = { itemView, course ->
                val action = MainFragmentDirections.actionMainToDetail(
                    courseId = course.id,
                    courseTitleArg = course.title
                )
                itemView.findNavController().navigate(action)
            }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.recyclerViewCourses)
        progressBar = view.findViewById(R.id.progressBar)
        editTextSearch = view.findViewById(R.id.editTextSearch)
        buttonFilter = view.findViewById(R.id.buttonFilter)
        layoutPublishDateSort = view.findViewById(R.id.layoutPublishDateSort)
        textViewPublishDateSortLabel = view.findViewById(R.id.textViewPublishDateSortLabel)
        imageViewPublishDateSortIcon = view.findViewById(R.id.imageViewPublishDateSortIcon)

        setupRecyclerView()
        setupSearch()
        setupFilterButton()
        setupPublishDateSortButton()
        observeCourses()
        observePublishDateSortDirection()
    }

    private fun setupPublishDateSortButton() {
        layoutPublishDateSort?.setOnClickListener {
            viewModel.publishDateSort()
        }
    }

    private fun observePublishDateSortDirection() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.publishDateSortDirection.collectLatest { direction ->
                    val activeColor = ContextCompat.getColor(requireContext(), R.color.green)
                    textViewPublishDateSortLabel?.setTextColor(activeColor)
                    imageViewPublishDateSortIcon?.imageTintList = ContextCompat.getColorStateList(requireContext(), R.color.green)

                    when (direction) {
                        PublishDateSortDirection.NONE -> {
                            imageViewPublishDateSortIcon?.setImageResource(R.drawable.arrow_down_up)
                        }
                        PublishDateSortDirection.ASC -> {
                            imageViewPublishDateSortIcon?.setImageResource(R.drawable.arrow_down_up)
                        }
                        PublishDateSortDirection.DESC -> {
                            imageViewPublishDateSortIcon?.setImageResource(R.drawable.arrow_down_up)
                        }
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        recyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = coursesAdapter
        }
    }

    private fun observeCourses() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.filteredCourses.collectLatest { courses ->
                        coursesAdapter.updateItems(courses)
                    }
                }
                launch {
                    viewModel.isLoading.collectLatest { isLoading ->
                        progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.error.collectLatest { errorMessage ->
                        errorMessage?.let {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun setupSearch() {
        editTextSearch?.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text.toString())
        }
        editTextSearch?.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                editTextSearch?.clearFocus()
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(editTextSearch?.windowToken, 0)
                true
            } else { false }
        }
    }

    private fun setupFilterButton() {
        buttonFilter?.setOnClickListener {
            showSortDialog()
        }
    }

    private fun showSortDialog() {
        val sortOptions = arrayOf(
            getString(R.string.on_default),
            getString(R.string.price_ascending),
            getString(R.string.price_descending),
            getString(R.string.rating_ascending),
            getString(R.string.rating_descending)
        )
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.sort))
            .setItems(sortOptions) { _, which ->
                when (which) {
                    0 -> viewModel.setSortType(SortType.NONE)
                    1 -> viewModel.setSortType(SortType.PRICE_ASC)
                    2 -> viewModel.setSortType(SortType.PRICE_DESC)
                    3 -> viewModel.setSortType(SortType.RATING_ASC)
                    4 -> viewModel.setSortType(SortType.RATING_DESC)
                }
            }
            .setNegativeButton(getString(R.string.cansel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recyclerView = null
        progressBar = null
        editTextSearch = null
        buttonFilter = null
        layoutPublishDateSort = null
        textViewPublishDateSortLabel = null
        imageViewPublishDateSortIcon = null
    }
}
