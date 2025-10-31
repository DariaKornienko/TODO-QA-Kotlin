package com.example.todoapp.background;

import androidx.work.WorkManager;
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
public final class SyncManager_Factory implements Factory<SyncManager> {
  private final Provider<WorkManager> workManagerProvider;

  public SyncManager_Factory(Provider<WorkManager> workManagerProvider) {
    this.workManagerProvider = workManagerProvider;
  }

  @Override
  public SyncManager get() {
    return newInstance(workManagerProvider.get());
  }

  public static SyncManager_Factory create(Provider<WorkManager> workManagerProvider) {
    return new SyncManager_Factory(workManagerProvider);
  }

  public static SyncManager newInstance(WorkManager workManager) {
    return new SyncManager(workManager);
  }
}
