package com.example.courses.presentation.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.courses.R
import com.example.courses.data.mapper.CoursesMapper
import com.example.courses.di.CoursesApp
import com.example.courses.presentation.vm.CoursesUiModel
import com.example.courses.presentation.vm.CoursesViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class DetailFragment : Fragment() {
    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory
    private val viewModel: CoursesViewModel by activityViewModels { viewModelFactory }
    private val args: DetailFragmentArgs by navArgs()
    private var currentCourse: CoursesUiModel? = null
    private var imageButtonBack: ImageButton? = null
    private var imageViewCover: ImageView? = null
    private var textViewTitle: TextView? = null
    private var textViewRatingOnImage: TextView? = null
    private var textViewDateOnImage: TextView? = null
    private var imageButtonFavorite: ImageButton? = null
    private var textViewPrice: TextView? = null
    private var textViewDescription: TextView? = null
    private var textViewPublishDate: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity().application as CoursesApp).appComponent.inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(
            R.layout.fragment_detail,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)

        imageButtonBack?.setOnClickListener {
            findNavController().popBackStack()
        }

        val courseId = args.courseId

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allCourses.collectLatest { allCourses ->
                    currentCourse = allCourses.find { it.id == courseId }
                    currentCourse?.let { detail ->
                        populateUi(detail)
                    }
                }
            }
        }

        imageButtonFavorite?.setOnClickListener {
            currentCourse?.let { course ->
                viewModel.favoriteStatus(course.id, !course.isFavorite)
            }
        }
    }

    private fun bindViews(view: View) {
        imageButtonBack = view.findViewById(R.id.imageButtonBack)
        imageViewCover = view.findViewById(R.id.imageViewCourseCoverDetail)
        textViewTitle = view.findViewById(R.id.textViewCourseTitleDetail)
        textViewRatingOnImage = view.findViewById(R.id.textViewCourseRateOnImageDetail)
        textViewDateOnImage = view.findViewById(R.id.textViewCourseSingleDateOnImageDetail)
        imageButtonFavorite = view.findViewById(R.id.imageButtonFavoriteDetail)
        textViewPrice = view.findViewById(R.id.textViewCoursePriceDetail)
        textViewDescription = view.findViewById(R.id.textViewCourseDescriptionDetail)
    }

    private fun populateUi(course: CoursesUiModel) {
        textViewTitle?.text = args.courseTitleArg.takeIf { it != getString(R.string.detail_courses) } ?: course.title
        textViewRatingOnImage?.text = course.rating.toString()
        textViewRatingOnImage?.visibility = if (course.rating > 0) View.VISIBLE else View.GONE

        val formattedStartDate =
            course.startDate?.let { CoursesMapper.formatDateForDisplay(it) } ?: ""
        textViewDateOnImage?.text = formattedStartDate
        textViewDateOnImage?.visibility =
            if (formattedStartDate.isNotEmpty()) View.VISIBLE else View.GONE

        textViewPrice?.text = course.formattedPrice
        textViewDescription?.text = course.description

        val formattedPublishDate =
            course.startDate?.let { CoursesMapper.formatDateForDisplay(it) } ?: ""
        textViewPublishDate?.text =
            if (formattedPublishDate.isNotEmpty()) "Published: $formattedPublishDate" else ""
        textViewPublishDate?.visibility =
            if (formattedPublishDate.isNotEmpty()) View.VISIBLE else View.GONE

        @androidx.annotation.DrawableRes val imageResource: Int = when (course.id) {
            100L -> R.drawable.course_java
            101L -> R.drawable.course_3d
            102L -> R.drawable.courses_python
            103L -> R.drawable.course_java
            104L -> R.drawable.course_3d
            else -> R.drawable.placeholder
        }
        imageViewCover?.setImageResource(imageResource)
        updateFavoriteButtonIcon(course.isFavorite)
    }

    private fun updateFavoriteButtonIcon(isFavorite: Boolean) {
        val favoriteIconRes = if (isFavorite) R.drawable.baseline_bookmark_24 else R.drawable.favorite
        val contentDescRes = if (isFavorite) R.string.favorite else R.string.favorite
        val tintColorRes = if (isFavorite) R.color.green else android.R.color.white

        imageButtonFavorite?.setImageResource(favoriteIconRes)
        imageButtonFavorite?.contentDescription = getString(contentDescRes)
        imageButtonFavorite?.setColorFilter(
            ContextCompat.getColor(requireContext(), tintColorRes)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        imageButtonBack = null
        imageViewCover = null
        textViewTitle = null
        textViewRatingOnImage = null
        textViewDateOnImage = null
        imageButtonFavorite = null
        textViewPrice = null
        textViewDescription = null
        textViewPublishDate = null
    }
}

