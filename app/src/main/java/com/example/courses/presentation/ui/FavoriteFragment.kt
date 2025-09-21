package com.example.courses.presentation.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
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
import com.example.courses.presentation.adapter.FavoriteCoursesAdapter
import com.example.courses.presentation.vm.CoursesViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavoriteFragment : Fragment() {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory
    private val viewModel: CoursesViewModel by activityViewModels { viewModelFactory }
    private lateinit var favoriteCoursesAdapter: FavoriteCoursesAdapter

    private var recyclerView: RecyclerView? = null
    private var progressBar: ProgressBar? = null
    private var textViewNoFavorites: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity().application as CoursesApp).appComponent.inject(this)
        favoriteCoursesAdapter = FavoriteCoursesAdapter(
            viewModel = viewModel,
            navigateToDetail = { itemView, course ->
                val action = FavoriteFragmentDirections.actionFavoritesToDetail(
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
        return inflater.inflate(
            R.layout.fragment_favorite,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewFavoriteCourses)
        progressBar = view.findViewById(R.id.progressBarFavorite)
        textViewNoFavorites = view.findViewById(R.id.textViewNoFavorites)

        setupRecyclerView()
        observeFavoriteCourses()

    }

    private fun setupRecyclerView() {
        recyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = favoriteCoursesAdapter
        }
    }

    private fun observeFavoriteCourses() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.favoriteCourses.collectLatest { favoriteCourses ->
                        if (favoriteCourses.isEmpty()) {
                            textViewNoFavorites?.visibility = View.VISIBLE
                            recyclerView?.visibility = View.GONE
                        } else {
                            textViewNoFavorites?.visibility = View.GONE
                            recyclerView?.visibility = View.VISIBLE
                            favoriteCoursesAdapter.updateItems(favoriteCourses)
                        }
                    }
                }

                launch {
                    viewModel.isLoading.collectLatest { isLoading ->
                        if (isLoading) {
                            progressBar?.visibility = View.VISIBLE
                        } else {
                            progressBar?.visibility = View.GONE
                        }
                    }
                }

                launch {
                    viewModel.error.collectLatest { errorMessage ->
                        errorMessage?.let {
                            Toast.makeText(
                                requireContext(),
                                it,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recyclerView = null
        progressBar = null
        textViewNoFavorites = null
    }
}