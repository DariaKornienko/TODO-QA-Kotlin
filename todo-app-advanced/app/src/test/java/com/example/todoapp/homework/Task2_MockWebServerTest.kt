package com.example.todoapp.homework

import com.example.todoapp.data.api.TodoApiService
import com.example.todoapp.data.model.TodoDto
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.Ignore
import retrofit2.Retrofit
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class Task2_MockWebServerTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: TodoApiService
    private lateinit var gson: Gson

    private fun fakeTodo(
        id: String? = null,
        title: String = "Task",
        description: String? = null,
        completed: Boolean = false,
        createdAt: Long = 1730455200000L,
        updatedAt: Long = 1730455200000L
    ): TodoDto {
        return TodoDto(
            id = id,
            title = title,
            description = description,
            completed = completed,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    @Before
    fun setup() {
        gson = Gson()

        mockWebServer = MockWebServer()
        mockWebServer.start()

        val okHttpClient = OkHttpClient.Builder()
            .readTimeout(2, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "TodoTestClient")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(TodoApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    /**
     * Тест 1: GET запрос - получение всех задач
     */
    @Test
    fun `test GET all todos returns list of tasks`() = runTest {
        val todos = listOf(
            fakeTodo(id = "1", title = "Task 1"),
            fakeTodo(id = "2", title = "Task 2", completed = true),
            fakeTodo(id = "3", title = "Task 3")
        )
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(gson.toJson(todos)))

        val response: Response<List<TodoDto>> = apiService.getAllTodos()
        assertTrue(response.isSuccessful)

        val body = response.body()
        requireNotNull(body)
        assertEquals(3, body.size)
        assertEquals("Task 1", body[0].title)

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos", recorded.path)
        assertEquals("GET", recorded.method)
    }

    /**
     * Тест 2: GET запрос - получение задачи по ID
     */
    @Test
    fun `test GET todo by id returns single task`() = runTest {
        val todo = fakeTodo(id = "42", title = "Answer", description = "life")
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(gson.toJson(todo)))

        val response: Response<TodoDto> = apiService.getTodoById("42")
        assertTrue(response.isSuccessful)
        val body = response.body()
        requireNotNull(body)
        assertEquals("42", body.id)
        assertEquals("Answer", body.title)

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos/42", recorded.path)
        assertEquals("GET", recorded.method)
    }

    /**
     * Тест 3: POST запрос - создание новой задачи
     */
    @Test
    fun `test POST creates new todo and returns it with id`() = runTest {
        val newTodo = fakeTodo(id = null, title = "New task", description = "create me")
        val createdTodo = newTodo.copy(id = "123", updatedAt = 1730455260000L)
        mockWebServer.enqueue(MockResponse().setResponseCode(201).setBody(gson.toJson(createdTodo)))

        val response: Response<TodoDto> = apiService.createTodo(newTodo)
        assertTrue(response.isSuccessful)

        val body = response.body()
        requireNotNull(body)
        assertEquals("123", body.id)

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos", recorded.path)
        assertEquals("POST", recorded.method)
        val sentJson = recorded.body.readUtf8()
        assertTrue(sentJson.contains("New task"))
        assertEquals("application/json; charset=UTF-8", recorded.getHeader("Content-Type"))
    }

    /**
     * Тест 4: PUT запрос - обновление существующей задачи
     */
    @Test
    fun `test PUT updates existing todo`() = runTest {
        val updated = fakeTodo(id = "15", title = "Updated", completed = true)
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(gson.toJson(updated)))

        val response: Response<TodoDto> = apiService.updateTodo("15", updated)
        assertTrue(response.isSuccessful)

        val body = response.body()
        requireNotNull(body)
        assertEquals("15", body.id)
        assertTrue(body.completed)

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos/15", recorded.path)
        assertEquals("PUT", recorded.method)
    }

    /**
     * Тест 5: DELETE запрос - удаление задачи
     */
    @Test
    fun `test DELETE removes todo`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(204))

        val response: Response<Void> = apiService.deleteTodo("99")
        assertTrue(response.isSuccessful)
        assertEquals(204, response.code())

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos/99", recorded.path)
        assertEquals("DELETE", recorded.method)
    }

    /**
     * Тест 6: Обработка ошибок - 404 Not Found
     */
    @Test
    fun `test handles 404 error correctly`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(404))

        val response: Response<TodoDto> = apiService.getTodoById("777")
        assertFalse(response.isSuccessful)
        assertEquals(404, response.code())

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos/777", recorded.path)
    }

    /**
     * Тест 7: Таймаут запроса
     */
    @Test
    fun `test request timeout throws exception`() = runTest {
        mockWebServer.enqueue(MockResponse().setBodyDelay(2, TimeUnit.SECONDS).setBody("{}"))

        val shortClient = OkHttpClient.Builder()
            .readTimeout(500, TimeUnit.MILLISECONDS)
            .build()

        val shortApi = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(shortClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TodoApiService::class.java)

        try {
            shortApi.getAllTodos()
            fail("Ожидали таймаут")
        } catch (e: Exception) {
            assertTrue(e is java.net.SocketTimeoutException)
        }
    }

    /**
     * Тест 8: Проверка заголовков запроса
     */
    @Test
    fun `test request contains correct headers`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("[]"))

        apiService.getAllTodos()

        val recorded = mockWebServer.takeRequest()
        assertEquals("TodoTestClient", recorded.getHeader("User-Agent"))
        assertTrue(recorded.getHeader("Accept")!!.contains("application/json"))
    }

    /**
     * Тест 9: Батчевая синхронизация
     */
    @Test
    fun `test batch sync sends multiple todos`() = runTest {
        val sendList = listOf(
            fakeTodo(id = null, title = "A"),
            fakeTodo(id = null, title = "B", completed = true)
        )

        val returnedList = listOf(
            fakeTodo(id = "1", title = "A"),
            fakeTodo(id = "2", title = "B", completed = true)
        )

        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(gson.toJson(returnedList)))

        val response: Response<List<TodoDto>> = apiService.syncTodos(sendList)
        assertTrue(response.isSuccessful)
        val body = response.body()
        requireNotNull(body)
        assertEquals(2, body.size)
        assertEquals("1", body[0].id)

        val recorded = mockWebServer.takeRequest()
        assertEquals("/todos/batch", recorded.path)
        assertEquals("POST", recorded.method)

        val sentJson = recorded.body.readUtf8()
        assertTrue(sentJson.contains("A"))
        assertTrue(sentJson.contains("B"))
    }
}