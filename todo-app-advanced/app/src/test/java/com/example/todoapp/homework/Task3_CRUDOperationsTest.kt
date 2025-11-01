package com.example.todoapp.homework

import com.example.todoapp.core.idling.IdlingResourceProvider
import com.example.todoapp.data.database.dao.TodoDao
import com.example.todoapp.data.api.TodoApiService
import com.example.todoapp.data.database.entity.Priority
import com.example.todoapp.data.database.entity.SyncStatus
import com.example.todoapp.data.database.entity.TodoEntity
import com.example.todoapp.data.model.TodoDto
import com.example.todoapp.data.network.NetworkManager
import com.example.todoapp.data.repository.CachedTodoRepository
import com.example.todoapp.domain.model.Todo
import com.example.todoapp.domain.model.TodoPriority
import com.example.todoapp.domain.model.TodoSyncStatus
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.Ignore
import retrofit2.Response
import java.util.Date

/**
 * Домашнее задание - Часть 3: Тестирование CRUD операций
 */
class Task3_CRUDOperationsTest {

    private lateinit var mockDao: TodoDao
    private lateinit var mockApiService: TodoApiService
    private lateinit var mockNetworkManager: NetworkManager
    private lateinit var mockIdlingResource: IdlingResourceProvider
    private lateinit var repository: CachedTodoRepository
    private fun testEntity(
        id: Long = 1L,
        title: String = "Test todo",
        isCompleted: Boolean = false,
        syncStatus: SyncStatus = SyncStatus.LOCAL,
        remoteId: String? = null,
        updatedAt: Date = Date()
    ) = TodoEntity(
        id = id,
        title = title,
        description = "desc",
        isCompleted = isCompleted,
        priority = Priority.NORMAL,
        category = null,
        dueDate = null,
        createdAt = Date(),
        updatedAt = updatedAt,
        syncStatus = syncStatus,
        remoteId = remoteId
    )

    private fun testDomain(
        id: Long = 0L,
        title: String = "Test todo",
        isCompleted: Boolean = false,
        syncStatus: TodoSyncStatus = TodoSyncStatus.LOCAL,
        remoteId: String? = null
    ) = Todo(
        id = id,
        title = title,
        description = "desc",
        isCompleted = isCompleted,
        priority = TodoPriority.NORMAL,
        category = null,
        dueDate = null,
        createdAt = Date(),
        updatedAt = Date(),
        syncStatus = syncStatus,
        remoteId = remoteId
    )

    private fun testDto(
        id: String? = "remote-1",
        localId: Long? = 1L,
        title: String = "Test todo",
        completed: Boolean = false,
        updatedAt: Long = System.currentTimeMillis(),
        createdAt: Long = updatedAt
    ) = TodoDto(
        id = id,
        localId = localId,
        userId = null,
        title = title,
        description = "desc",
        completed = completed,
        priority = "NORMAL",
        category = null,
        dueDate = null,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncStatus = "SYNCED"
    )

    @Before
    fun setup() {
        mockDao = mockk(relaxed = true)
        mockApiService = mockk(relaxed = true)
        mockNetworkManager = mockk(relaxed = true)
        mockIdlingResource = mockk(relaxed = true)

        every { mockNetworkManager.isNetworkAvailable() } returns true

        repository = CachedTodoRepository(
            mockDao,
            mockApiService,
            mockNetworkManager,
            mockIdlingResource
        )
    }

    /**
     * Тест 1: CREATE - Полный цикл создания задачи
     */
    @Test
    fun `test CREATE operation full cycle with sync`() = runTest {
        val now = System.currentTimeMillis()

        coEvery { mockDao.insertTodo(any()) } returns 1L

        coEvery { mockDao.getTodoById(1L) } returns testEntity(
            id = 1L,
            title = "Create me",
            syncStatus = SyncStatus.PENDING,
            remoteId = null,
            updatedAt = Date(now)
        )

        // 3) сервер всё принял и выдал remote id
        coEvery { mockApiService.createTodo(any()) } returns Response.success(
            testDto(
                id = "remote-1",
                localId = 1L,
                title = "Create me",
                createdAt = now,
                updatedAt = now
            )
        )

        val newId = repository.insertTodo(
            testDomain(
                id = 0L,
                title = "Create me",
                syncStatus = TodoSyncStatus.LOCAL
            )
        )

        assertEquals(1L, newId)

        coVerify(exactly = 1) { mockDao.insertTodo(any()) }
        verify(exactly = 1) { mockNetworkManager.isNetworkAvailable() }
        coVerify(exactly = 1) { mockApiService.createTodo(match { it.title == "Create me" }) }
        coVerify(exactly = 1) {
            mockDao.updateRemoteId(1L, "remote-1", SyncStatus.SYNCED)
        }
    }

    /**
     * Тест 2: READ - Чтение с приоритетом локальных данных
     */
    @Test
    fun `test READ operation uses local database first`() = runTest {
        val entities = listOf(
            testEntity(id = 10L, title = "one"),
            testEntity(id = 11L, title = "two")
        )
        every { mockDao.getAllTodos() } returns flowOf(entities)

        val list = repository.getAllTodos().first()

        assertEquals(2, list.size)
        assertEquals("one", list[0].title)

        verify(exactly = 1) { mockDao.getAllTodos() }
        coVerify(exactly = 0) { mockApiService.getAllTodos() }
    }

    /**
     * Тест 3: UPDATE - Обновление с отложенной синхронизацией
     */
    @Test
    fun `test UPDATE operation with delayed sync`() = runTest {

        every { mockNetworkManager.isNetworkAvailable() } returns false

        repository.updateTodo(
            testDomain(
                id = 5L,
                title = "update me",
                syncStatus = TodoSyncStatus.SYNCED
            )
        )

        coVerify(exactly = 1) { mockDao.updateTodo(any()) }
        coVerify(exactly = 0) { mockApiService.updateTodo(any(), any()) }
        every { mockNetworkManager.isNetworkAvailable() } returns true

        coEvery { mockDao.getTodosBySyncStatus(SyncStatus.PENDING) } returns listOf(
            testEntity(
                id = 5L,
                title = "update me",
                syncStatus = SyncStatus.PENDING,
                remoteId = "remote-5"
            )
        )

        coEvery { mockApiService.syncTodos(any()) } returns Response.success(
            listOf(
                testDto(id = "remote-5", localId = 5L)
            )
        )

        coEvery { mockApiService.getUpdatedTodos(any()) } returns Response.success(emptyList())

        repository.syncWithRemote()

        coVerify(exactly = 1) { mockApiService.syncTodos(match { it.size == 1 }) }
        coVerify { mockDao.updateRemoteId(5L, "remote-5", SyncStatus.SYNCED) }
    }

    /**
     * Тест 4: DELETE - Удаление с маркировкой
     */
    @Test
    fun `test DELETE operation with marking strategy`() = runTest {
        every { mockNetworkManager.isNetworkAvailable() } returns true

        coEvery { mockDao.getTodoById(1L) } returns testEntity(
            id = 1L,
            title = "remote todo",
            syncStatus = SyncStatus.SYNCED,
            remoteId = "remote-1"
        )

        coEvery { mockApiService.deleteTodo("remote-1") } returns Response.success(null)

        repository.deleteTodoById(1L)

        coVerify { mockDao.updateTodo(match { it.description?.startsWith("__DELETED__") == true }) }
        coVerify { mockApiService.deleteTodo("remote-1") }
        coVerify { mockDao.deleteTodoById(1L) }
    }

    /**
     * Тест 5: Конфликт при синхронизации
     */
    @Test
    fun `test sync conflict resolution keeps latest version`() = runTest {
        every { mockNetworkManager.isNetworkAvailable() } returns true

        val localUpdated = Date(System.currentTimeMillis() - 60_000)
        every { mockDao.getAllTodos() } returns flowOf(
            listOf(
                testEntity(
                    id = 10L,
                    title = "local title",
                    remoteId = "r-1",
                    syncStatus = SyncStatus.PENDING,
                    updatedAt = localUpdated
                )
            )
        )

        coEvery { mockDao.getTodosBySyncStatus(SyncStatus.PENDING) } returns emptyList()

        val remoteUpdated = System.currentTimeMillis()
        coEvery { mockApiService.getUpdatedTodos(any()) } returns Response.success(
            listOf(
                testDto(
                    id = "r-1",
                    localId = null,
                    title = "remote title",
                    updatedAt = remoteUpdated,
                    createdAt = remoteUpdated
                )
            )
        )

        repository.syncWithRemote()

        coVerify { mockDao.updateTodo(match { it.title == "remote title" && it.id == 10L }) }
    }

    /**
     * Тест 6: Батчевая синхронизация
     */
    @Test
    fun `test batch sync sends multiple pending todos`() = runTest {
        every { mockNetworkManager.isNetworkAvailable() } returns true

        coEvery { mockDao.getTodosBySyncStatus(SyncStatus.PENDING) } returns listOf(
            testEntity(id = 1L, title = "p1", syncStatus = SyncStatus.PENDING),
            testEntity(id = 2L, title = "p2", syncStatus = SyncStatus.PENDING)
        )

        coEvery { mockApiService.syncTodos(any()) } returns Response.success(
            listOf(
                testDto(id = "remote-1", localId = 1L),
                testDto(id = "remote-2", localId = 2L)
            )
        )

        coEvery { mockApiService.getUpdatedTodos(any()) } returns Response.success(emptyList())
        repository.syncWithRemote()
        coVerify(exactly = 1) { mockApiService.syncTodos(match { it.size == 2 }) }
        coVerify { mockDao.updateRemoteId(1L, "remote-1", SyncStatus.SYNCED) }
        coVerify { mockDao.updateRemoteId(2L, "remote-2", SyncStatus.SYNCED) }
    }

    /**
     * Тест 7: Offline режим
     */
    @Test
    fun `test offline mode accumulates changes`() = runTest {

        every { mockNetworkManager.isNetworkAvailable() } returns false
        coEvery { mockDao.insertTodo(any()) } returnsMany listOf(1L, 2L)

        repository.insertTodo(testDomain(title = "offline 1"))
        repository.insertTodo(testDomain(title = "offline 2"))

        coVerify(exactly = 0) { mockApiService.createTodo(any()) }
        coVerify(exactly = 2) { mockDao.insertTodo(any()) }
        every { mockNetworkManager.isNetworkAvailable() } returns true

        coEvery { mockDao.getTodosBySyncStatus(SyncStatus.PENDING) } returns listOf(
            testEntity(id = 1L, title = "offline 1", syncStatus = SyncStatus.PENDING),
            testEntity(id = 2L, title = "offline 2", syncStatus = SyncStatus.PENDING)
        )
        coEvery { mockApiService.syncTodos(any()) } returns Response.success(
            listOf(
                testDto(id = "r1", localId = 1L),
                testDto(id = "r2", localId = 2L)
            )
        )
        coEvery { mockApiService.getUpdatedTodos(any()) } returns Response.success(emptyList())
        repository.syncWithRemote()
        coVerify { mockApiService.syncTodos(match { it.size == 2 }) }
    }

    /**
     * Тест 8: Каскадное удаление
     */
    @Test
    fun `test cascade delete operations`() = runTest {
        repository.deleteAllTodos()
        coVerify { mockDao.deleteAllTodos() }

        repository.deleteCompletedTodos()
        coVerify { mockDao.deleteCompletedTodos() }
    }

    /**
     * Тест 9: Восстановление после сбоя
     */
    @Test
    fun `test recovery after sync failure`() = runTest {
        every { mockNetworkManager.isNetworkAvailable() } returns true

        coEvery { mockDao.getTodosBySyncStatus(SyncStatus.PENDING) } returns listOf(
            testEntity(id = 1L, title = "to sync", syncStatus = SyncStatus.PENDING)
        )

        coEvery { mockApiService.syncTodos(any()) } returns Response.error(
            500,
            okhttp3.ResponseBody.create(null, "error")
        )

        coEvery { mockApiService.getUpdatedTodos(any()) } returns Response.success(emptyList())
        repository.syncWithRemote()
        coVerify(exactly = 0) { mockDao.updateRemoteId(1L, any(), any()) }

        coEvery { mockApiService.syncTodos(any()) } returns Response.success(
            listOf(testDto(id = "rem-1", localId = 1L))
        )

        repository.syncWithRemote()
        coVerify { mockDao.updateRemoteId(1L, "rem-1", SyncStatus.SYNCED) }
    }

    /**
     * Тест 10: Инкрементальная синхронизация
     */
    @Test
    fun `test incremental sync downloads only recent changes`() = runTest {
        every { mockNetworkManager.isNetworkAvailable() } returns true

        every { mockDao.getAllTodos() } returns flowOf(emptyList())

        val now = System.currentTimeMillis()
        coEvery { mockApiService.syncTodos(any()) } returns Response.success(emptyList())
        coEvery { mockDao.getTodosBySyncStatus(SyncStatus.PENDING) } returns emptyList()

        coEvery { mockApiService.getUpdatedTodos(any()) } returns Response.success(
            listOf(
                testDto(
                    id = "remote-new",
                    title = "from server",
                    createdAt = now,
                    updatedAt = now
                )
            )
        )

        repository.syncWithRemote()

        coVerify { mockDao.insertTodo(any()) }
    }
}