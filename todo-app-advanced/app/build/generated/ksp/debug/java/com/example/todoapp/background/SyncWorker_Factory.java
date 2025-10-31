package com.example.todoapp.background;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.example.todoapp.domain.repository.TodoRepository;
import dagger.internal.DaggerGenerated;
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
public final class SyncWorker_Factory {
  private final Provider<TodoRepository> todoRepositoryProvider;

  public SyncWorker_Factory(Provider<TodoRepository> todoRepositoryProvider) {
    this.todoRepositoryProvider = todoRepositoryProvider;
  }

  public SyncWorker get(Context context, WorkerParameters workerParams) {
    return newInstance(context, workerParams, todoRepositoryProvider.get());
  }

  public static SyncWorker_Factory create(Provider<TodoRepository> todoRepositoryProvider) {
    return new SyncWorker_Factory(todoRepositoryProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters workerParams,
      TodoRepository todoRepository) {
    return new SyncWorker(context, workerParams, todoRepository);
  }
}
