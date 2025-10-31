package com.example.todoapp.presentation.viewmodel;

import com.example.todoapp.background.SyncManager;
import com.example.todoapp.core.idling.IdlingResourceProvider;
import com.example.todoapp.data.network.NetworkManager;
import com.example.todoapp.domain.repository.TodoRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class TodoViewModel_Factory implements Factory<TodoViewModel> {
  private final Provider<TodoRepository> todoRepositoryProvider;

  private final Provider<NetworkManager> networkManagerProvider;

  private final Provider<SyncManager> syncManagerProvider;

  private final Provider<IdlingResourceProvider> idlingResourceProvider;

  public TodoViewModel_Factory(Provider<TodoRepository> todoRepositoryProvider,
      Provider<NetworkManager> networkManagerProvider, Provider<SyncManager> syncManagerProvider,
      Provider<IdlingResourceProvider> idlingResourceProvider) {
    this.todoRepositoryProvider = todoRepositoryProvider;
    this.networkManagerProvider = networkManagerProvider;
    this.syncManagerProvider = syncManagerProvider;
    this.idlingResourceProvider = idlingResourceProvider;
  }

  @Override
  public TodoViewModel get() {
    return newInstance(todoRepositoryProvider.get(), networkManagerProvider.get(), syncManagerProvider.get(), idlingResourceProvider.get());
  }

  public static TodoViewModel_Factory create(Provider<TodoRepository> todoRepositoryProvider,
      Provider<NetworkManager> networkManagerProvider, Provider<SyncManager> syncManagerProvider,
      Provider<IdlingResourceProvider> idlingResourceProvider) {
    return new TodoViewModel_Factory(todoRepositoryProvider, networkManagerProvider, syncManagerProvider, idlingResourceProvider);
  }

  public static TodoViewModel newInstance(TodoRepository todoRepository,
      NetworkManager networkManager, SyncManager syncManager,
      IdlingResourceProvider idlingResource) {
    return new TodoViewModel(todoRepository, networkManager, syncManager, idlingResource);
  }
}
