package com.example.todoapp.homework

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.todoapp.data.database.TodoDatabase
import com.example.todoapp.data.database.dao.TodoDao
import com.example.todoapp.data.database.entity.TodoEntity
import com.example.todoapp.data.database.entity.Priority
import com.example.todoapp.data.database.entity.SyncStatus
import com.example.todoapp.data.api.TodoApiService
import com.example.todoapp.data.network.NetworkManager
import com.example.todoapp.data.repository.CachedTodoRepository
import com.example.todoapp.core.idling.IdlingResourceProvider
import com.example.todoapp.domain.model.Todo
import com.example.todoapp.domain.model.TodoPriority
import com.example.todoapp.domain.model.TodoSyncStatus
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.Ignore
import org.junit.runner.RunWith
import java.util.Date


@RunWith(AndroidJUnit4::class)
class Task1_SQLiteMockTest {

    private lateinit var database: TodoDatabase
    private lateinit var todoDao: TodoDao
    private lateinit var mockApiService: TodoApiService
    private lateinit var mockNetworkManager: NetworkManager
    private lateinit var mockIdlingResource: IdlingResourceProvider
    private lateinit var repository: CachedTodoRepository
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        database = Room.inMemoryDatabaseBuilder(
            context,
            TodoDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        todoDao = database.todoDao()

        mockApiService = mockk(relaxed = true)
        mockNetworkManager = mockk(relaxed = true)
        mockIdlingResource = mockk(relaxed = true)

        every { mockNetworkManager.isNetworkAvailable() } returns true

        repository = CachedTodoRepository(
            todoDao = todoDao,
            apiService = mockApiService,
            networkManager = mockNetworkManager,
            idlingResource= mockIdlingResource
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    /**
     * Тест 1: Получение всех задач из in-memory БД
     */
    @Test
    fun `test getAllTodos returns all tasks from database`() = runTest {

        repository.insertTodo(
            Todo(
                title = "Task 1",
                description = "desc 1",
                priority = TodoPriority.LOW
            )
        )
        repository.insertTodo(
            Todo(
                title = "Task 2",
                description = "desc 2",
                priority = TodoPriority.NORMAL
            )
        )
        repository.insertTodo(
            Todo(
                title = "Task 3",
                description = "desc 3",
                priority = TodoPriority.HIGH
            )
        )

        val all = repository.getAllTodos().first()

        assertEquals(3, all.size)
        assertTrue(all.any { it.title == "Task 1" })
        assertTrue(all.any { it.title == "Task 2" })
        assertTrue(all.any { it.title == "Task 3" })
    }

    /**
     * Тест 2: Создание новой задачи без интернета
     */
    @Test
    fun `test insertTodo saves locally when no network`() = runTest {
        every { mockNetworkManager.isNetworkAvailable() } returns false

        val offlineTodo = Todo(
            title = "Offline task",
            description = "should be pending"
        )

        repository.insertTodo(offlineTodo)

        val all = repository.getAllTodos().first()
        assertEquals(1, all.size)
        assertEquals(TodoSyncStatus.PENDING, all.first().syncStatus)

        coVerify(exactly = 0) { mockApiService.createTodo(any()) }
    }


    /**
     * Тест 3: Поиск задач по ключевому слову
     */
    @Test
    fun `test searchTodos returns filtered tasks`() = runTest {
        repository.insertTodo(
            Todo(
                title = "Buy milk",
                description = "shop",
                priority = TodoPriority.LOW
            )
        )
        repository.insertTodo(
            Todo(
                title = "Read book",
                description = "home",
                priority = TodoPriority.LOW
            )
        )
        repository.insertTodo(
            Todo(
                title = "Buy tickets",
                description = "travel",
                priority = TodoPriority.LOW
            )
        )

        val result = repository.searchTodos("buy").first()

        assertEquals(2, result.size)
        assertTrue(result.all { it.title.lowercase().contains("buy") })
    }

    /**
     * Тест 4: Обновление статуса задачи (выполнено/не выполнено)
     */
    @Test
    fun `test toggleCompletion changes task status`() = runTest {

        repository.insertTodo(
            Todo(
                title = "Do homework",
                description = "toggle me",
                priority = TodoPriority.NORMAL,
                isCompleted = false
            )
        )

        val before = repository.getAllTodos().first().first()
        val id = before.id

        repository.toggleCompletion(id)

        val after = repository.getAllTodos().first().first { it.id == id }

        assertTrue(after.isCompleted)
        assertEquals(TodoSyncStatus.PENDING, after.syncStatus)
    }

    /**
     * Тест 5: Получение статистики (количество активных/выполненных задач)
     */
    @Test
    fun `test getStatistics returns correct counts`() = runTest {
        repository.insertTodo(
            Todo(
                title = "Active 1",
                isCompleted = false
            )
        )
        repository.insertTodo(
            Todo(
                title = "Active 2",
                isCompleted = false
            )
        )
        repository.insertTodo(
            Todo(
                title = "Done 1",
                isCompleted = true
            )
        )

        val active = repository.getActiveCount().first()
        val completed = repository.getCompletedCount().first()

        assertEquals(2, active)
        assertEquals(1, completed)
    }

    /**
     * Тест 6: Удаление выполненных задач
     */
    @Test
    fun `test deleteCompletedTodos removes only completed tasks`() = runTest {
        repository.insertTodo(
            Todo(
                title = "Completed 1",
                isCompleted = true
            )
        )
        repository.insertTodo(
            Todo(
                title = "Completed 2",
                isCompleted = true
            )
        )
        repository.insertTodo(
            Todo(
                title = "Active 1",
                isCompleted = false
            )
        )

        repository.deleteCompletedTodos()

        val all = repository.getAllTodos().first()
        assertEquals(1, all.size)
        assertFalse(all.first().isCompleted)
    }

    /**
     * Тест 7: Фильтрация по приоритету
     */
    @Test
    fun `test getTodosByPriority returns filtered tasks`() = runTest {
        repository.insertTodo(
            Todo(
                title = "High 1",
                priority = TodoPriority.HIGH
            )
        )
        repository.insertTodo(
            Todo(
                title = "Low 1",
                priority = TodoPriority.LOW
            )
        )
        repository.insertTodo(
            Todo(
                title = "High 2",
                priority = TodoPriority.HIGH
            )
        )

        val highs = repository.getTodosByPriority(TodoPriority.HIGH).first()

        assertEquals(2, highs.size)
        assertTrue(highs.all { it.priority == TodoPriority.HIGH })
    }
}