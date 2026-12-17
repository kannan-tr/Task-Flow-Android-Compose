package com.example.taskflow.presentation.feature_tasks

import app.cash.turbine.test
import com.example.taskflow.MainDispatcherRule
import com.example.taskflow.data.local.TaskEntity
import com.example.taskflow.data.local.TaskLocalDBRepositoryImpl
import com.example.taskflow.domain.model.Priority
import com.example.taskflow.domain.model.TaskFilter
import com.example.taskflow.domain.model.TaskStatus
import com.example.taskflow.presentation.components.UIState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ViewAllTaskViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var localDBRepository: TaskLocalDBRepositoryImpl
    private lateinit var viewModel: ViewAllTaskViewModel

    private val sampleTask1 = TaskEntity(
        taskId = 1,
        taskTitle = "Learn Kotlin",
        taskDescription = "Learn Kotlin Coroutines and Flows",
        taskPriority = Priority.HIGH,
        taskStatus = TaskStatus.PENDING
    )

    private val sampleTask2 = TaskEntity(
        taskId = 2,
        taskTitle = "Learn Jetpack Compose",
        taskDescription = "Build UI using Compose",
        taskPriority = Priority.MEDIUM,
        taskStatus = TaskStatus.COMPLETED
    )

    @Before
    fun setup() {
        localDBRepository = mockk(relaxed = true)
        every { localDBRepository.tasks } returns flowOf(emptyList())
        every { localDBRepository.searchTasks(any()) } returns flowOf(emptyList())
        viewModel = ViewAllTaskViewModel(localDBRepository)
    }

    // ==================== loadData() / uiState Tests ====================

    @Test
    fun `loadData emits Success state when tasks exist`() = runTest {
        val tasks = listOf(sampleTask1, sampleTask2)
        every { localDBRepository.tasks } returns flowOf(tasks)

        viewModel.loadData()

        assertEquals(UIState.Success(tasks), viewModel.uiState.value)
    }

    @Test
    fun `loadData emits Empty state when tasks list is empty`() = runTest {
        every { localDBRepository.tasks } returns flowOf(emptyList())

        viewModel.loadData()

        assertEquals(UIState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `loadData emits Error state when repository flow throws exception`() = runTest {
        every { localDBRepository.tasks } returns flow { throw Exception("Database connection error") }

        viewModel.loadData()

        assertEquals(UIState.Error("Database connection error"), viewModel.uiState.value)
    }

    // ==================== Search and Filter State Tests ====================

    @Test
    fun `setSearchQuery updates searchQuery StateFlow`() = runTest {
        viewModel.setSearchQuery("Kotlin")

        assertEquals("Kotlin", viewModel.searchQuery.value)
    }

    @Test
    fun `onFilterChange updates selectedFilter StateFlow`() = runTest {
        viewModel.onFilterChange(TaskFilter.COMPLETED)

        assertEquals(TaskFilter.COMPLETED, viewModel.selectedFilter.value)
    }

    // ==================== taskUiState (Search & Filter Combine) Tests ====================

    @Test
    fun `taskUiState emits Success with all tasks when filter is ALL`() = runTest {
        val tasks = listOf(sampleTask1, sampleTask2)
        every { localDBRepository.searchTasks("") } returns flowOf(tasks)

        viewModel.taskUiState.test {
            advanceTimeBy(300.milliseconds)
            runCurrent()

            assertEquals(UIState.Success(tasks), viewModel.taskUiState.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `taskUiState filters tasks by status when specific filter is selected`() = runTest {
        val tasks = listOf(sampleTask1, sampleTask2)
        every { localDBRepository.searchTasks("") } returns flowOf(tasks)

        viewModel.taskUiState.test {
            advanceTimeBy(300.milliseconds)
            runCurrent()

            viewModel.onFilterChange(TaskFilter.COMPLETED)
            runCurrent()

            assertEquals(UIState.Success(listOf(sampleTask2)), viewModel.taskUiState.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `taskUiState emits Empty when no tasks match the filter`() = runTest {
        val tasks = listOf(sampleTask1) // PENDING task only
        every { localDBRepository.searchTasks("") } returns flowOf(tasks)

        viewModel.taskUiState.test {
            advanceTimeBy(300.milliseconds)
            runCurrent()

            viewModel.onFilterChange(TaskFilter.COMPLETED)
            runCurrent()

            assertEquals(UIState.Empty, viewModel.taskUiState.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `taskUiState emits Error when searchTasks throws exception`() = runTest {
        every { localDBRepository.searchTasks("") } returns flow { throw Exception("Search error") }

        viewModel.taskUiState.test {
            advanceTimeBy(300.milliseconds)
            runCurrent()

            assertEquals(UIState.Error("Search error"), viewModel.taskUiState.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ==================== addTask() Tests ====================

    @Test
    fun `addTask emits Loading then Success after delay`() = runTest {
        val updatedTasks = listOf(sampleTask1)
        coEvery { localDBRepository.addTask(sampleTask1) } returns Unit
        every { localDBRepository.tasks } returns flowOf(updatedTasks)

        viewModel.uiState.test {
            skipItems(1)

            viewModel.addTask(sampleTask1)

            assertEquals(UIState.Loading, awaitItem())

            advanceTimeBy(2000.milliseconds)
            runCurrent()

            assertEquals(UIState.Success(updatedTasks), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { localDBRepository.addTask(sampleTask1) }
    }

    @Test
    fun `addTask emits Error when repository throws exception`() = runTest {
        coEvery { localDBRepository.addTask(sampleTask1) } throws Exception("Add task failed")

        viewModel.addTask(sampleTask1)

        assertEquals(UIState.Error("Add task failed"), viewModel.uiState.value)
    }

    // ==================== updateTask() Tests ====================

    @Test
    fun `updateTask emits Loading then Success after delay`() = runTest {
        val updatedTask = sampleTask1.copy(taskStatus = TaskStatus.COMPLETED)
        val updatedTasks = listOf(updatedTask)
        coEvery { localDBRepository.updateTask(updatedTask) } returns Unit
        every { localDBRepository.tasks } returns flowOf(updatedTasks)

        viewModel.uiState.test {
            skipItems(1)

            viewModel.updateTask(updatedTask)

            assertEquals(UIState.Loading, awaitItem())

            advanceTimeBy(2000.milliseconds)
            runCurrent()

            assertEquals(UIState.Success(updatedTasks), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { localDBRepository.updateTask(updatedTask) }
    }

    @Test
    fun `updateTask emits Error when repository throws exception`() = runTest {
        coEvery { localDBRepository.updateTask(sampleTask1) } throws Exception("Update task failed")

        viewModel.updateTask(sampleTask1)

        assertEquals(UIState.Error("Update task failed"), viewModel.uiState.value)
    }

    // ==================== deleteTask() Tests ====================

    @Test
    fun `deleteTask emits Loading then Empty when last task is deleted`() = runTest {
        coEvery { localDBRepository.deleteTask(sampleTask1.taskId) } returns Unit
        every { localDBRepository.tasks } returns flowOf(emptyList())

        viewModel.uiState.test {
            skipItems(1)

            viewModel.deleteTask(sampleTask1.taskId)

            assertEquals(UIState.Loading, awaitItem())

            advanceTimeBy(2000.milliseconds)
            runCurrent()

            assertEquals(UIState.Empty, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { localDBRepository.deleteTask(sampleTask1.taskId) }
    }

    @Test
    fun `deleteTask emits Error when repository throws exception`() = runTest {
        coEvery { localDBRepository.deleteTask(sampleTask1.taskId) } throws Exception("Delete task failed")

        viewModel.deleteTask(sampleTask1.taskId)

        assertEquals(UIState.Error("Delete task failed"), viewModel.uiState.value)
    }
}
