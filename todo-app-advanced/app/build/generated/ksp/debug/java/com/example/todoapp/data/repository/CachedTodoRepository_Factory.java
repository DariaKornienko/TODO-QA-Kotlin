package com.example.todoapp.data.repository;

import com.example.todoapp.core.idling.IdlingResourceProvider;
import com.example.todoapp.data.api.TodoApiService;
import com.example.todoapp.data.database.dao.TodoDao;
import com.example.todoapp.data.network.NetworkManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class CachedTodoRepository_Factory implements Factory<CachedTodoRepository> {
  private final Provider<TodoDao> todoDaoProvider;

  private final Provider<TodoApiService> apiServiceProvider;

  private final Provider<NetworkManager> networkManagerProvider;

  private final Provider<IdlingResourceProvider> idlingResourceProvider;

  public CachedTodoRepository_Factory(Provider<TodoDao> todoDaoProvider,
      Provider<TodoApiService> apiServiceProvider, Provider<NetworkManager> networkManagerProvider,
      Provider<IdlingResourceProvider> idlingResourceProvider) {
    this.todoDaoProvider = todoDaoProvider;
    this.apiServiceProvider = apiServiceProvider;
    this.networkManagerProvider = networkManagerProvider;
    this.idlingResourceProvider = idlingResourceProvider;
  }

  @Override
  public CachedTodoRepository get() {
    return newInstance(todoDaoProvider.get(), apiServiceProvider.get(), networkManagerProvider.get(), idlingResourceProvider.get());
  }

  public static CachedTodoRepository_Factory create(Provider<TodoDao> todoDaoProvider,
      Provider<TodoApiService> apiServiceProvider, Provider<NetworkManager> networkManagerProvider,
      Provider<IdlingResourceProvider> idlingResourceProvider) {
    return new CachedTodoRepository_Factory(todoDaoProvider, apiServiceProvider, networkManagerProvider, idlingResourceProvider);
  }

  public static CachedTodoRepository newInstance(TodoDao todoDao, TodoApiService apiService,
      NetworkManager networkManager, IdlingResourceProvider idlingResource) {
    return new CachedTodoRepository(todoDao, apiService, networkManager, idlingResource);
  }
}
