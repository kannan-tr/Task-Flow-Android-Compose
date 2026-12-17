package com.example.taskflow

import app.cash.turbine.test
import com.example.taskflow.data.local.TaskEntity
import com.example.taskflow.data.local.TaskLocalDBRepositoryImpl
import com.example.taskflow.domain.model.Priority
import com.example.taskflow.domain.model.TaskStatus
import com.example.taskflow.presentation.components.UIState
import com.example.taskflow.presentation.feature_dashboard.viewmodel.TaskLocalDBViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class TaskLocalDBViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var localDBRepository: TaskLocalDBRepositoryImpl
    private lateinit var viewModel: TaskLocalDBViewModel

    private val sampleTask1 = TaskEntity(1, "Buy groceries", "Milk, eggs, bread", Priority.HIGH, TaskStatus.PENDING)
    private val sampleTask2 = TaskEntity(2, "Buy fruits", "Apple, Orange, Mango", Priority.MEDIUM, TaskStatus.PENDING)


    @Before
    fun setup() {
        localDBRepository = mockk(relaxed = true)
        every { localDBRepository.tasks } returns flowOf(emptyList())
        viewModel = TaskLocalDBViewModel(localDBRepository)
    }

    @Test
    fun `test loadData() with Success State` () = runTest {
        val tasks = listOf(sampleTask1, sampleTask2)
        every { localDBRepository.tasks } returns flowOf(tasks)

        viewModel.loadData()

        assertEquals(UIState.Success(tasks), viewModel.uiState.value)
        assertEquals(UIState.Success(tasks), viewModel.uiState.value)
    }

    @Test
    fun `loadData() emits Empty when repository returns empty list`() = runTest {
        every { localDBRepository.tasks } returns flowOf(emptyList())

        viewModel.loadData()

        assertEquals(UIState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `addTask sets Loading then transitions to Success after delay`() = runTest {
        val updatedTasks = listOf(sampleTask1)
        coEvery { localDBRepository.addTask(sampleTask1) } returns Unit
        every { localDBRepository.tasks } returns flowOf(updatedTasks)

        viewModel.uiState.test {
            // Skip initial state before addTask() is called
            skipItems(1)

            viewModel.addTask(sampleTask1)

            // 1. Immediately enters Loading before the 2000ms delay completes
            assertEquals(UIState.Loading, awaitItem())

            // 2. Advance virtual clock by 2000ms
            advanceTimeBy(2000.milliseconds)
            runCurrent()

            // 3. Transitions to Success with updated list
            assertEquals(UIState.Success(updatedTasks), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { localDBRepository.addTask(sampleTask1) }
    }

    @Test
    fun `addTask emits Error when repository throws exception`() = runTest {
        coEvery { localDBRepository.addTask(sampleTask1) } throws Exception("Insert failed")

        viewModel.addTask(sampleTask1)

        assertEquals(UIState.Error("Insert failed"), viewModel.uiState.value)
    }

    // ==================== updateTask() Tests ====================

    @Test
    fun `updateTask sets Loading then transitions to Success after delay`() = runTest {
        val updatedTask = sampleTask1.copy(taskStatus = TaskStatus.COMPLETED)
        val updatedList = listOf(updatedTask)
        coEvery { localDBRepository.updateTask(updatedTask) } returns Unit
        every { localDBRepository.tasks } returns flowOf(updatedList)

        viewModel.uiState.test {
            skipItems(1)

            viewModel.updateTask(updatedTask)

            assertEquals(UIState.Loading, awaitItem())

            advanceTimeBy(2000.milliseconds)
            runCurrent()

            assertEquals(UIState.Success(updatedList), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { localDBRepository.updateTask(updatedTask) }
    }

    @Test
    fun `updateTask emits Error when repository throws exception`() = runTest {
        coEvery { localDBRepository.updateTask(sampleTask1) } throws Exception("Update failed")

        viewModel.updateTask(sampleTask1)

        assertEquals(UIState.Error("Update failed"), viewModel.uiState.value)
    }

    // ==================== deleteTask() Tests ====================

    @Test
    fun `deleteTask emits Empty when last task is deleted`() = runTest {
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
    fun `deleteTask emits Success when remaining tasks still exist`() = runTest {
        val remainingTasks = listOf(sampleTask2)
        coEvery { localDBRepository.deleteTask(sampleTask1.taskId) } returns Unit
        every { localDBRepository.tasks } returns flowOf(remainingTasks)

        viewModel.uiState.test {
            skipItems(1)

            viewModel.deleteTask(sampleTask1.taskId)

            assertEquals(UIState.Loading, awaitItem())

            advanceTimeBy(2000.milliseconds)
            runCurrent()

            assertEquals(UIState.Success(remainingTasks), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { localDBRepository.deleteTask(sampleTask1.taskId) }
    }

    @Test
    fun `deleteTask emits Error when repository throws exception`() = runTest {
        coEvery { localDBRepository.deleteTask(sampleTask1.taskId) } throws Exception("Delete failed")

        viewModel.deleteTask(sampleTask1.taskId)

        assertEquals(UIState.Error("Delete failed"), viewModel.uiState.value)
    }
}