package com.example.todoapp.receiver;

import com.example.todoapp.background.SyncManager;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<SyncManager> syncManagerProvider;

  public BootReceiver_MembersInjector(Provider<SyncManager> syncManagerProvider) {
    this.syncManagerProvider = syncManagerProvider;
  }

  public static MembersInjector<BootReceiver> create(Provider<SyncManager> syncManagerProvider) {
    return new BootReceiver_MembersInjector(syncManagerProvider);
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectSyncManager(instance, syncManagerProvider.get());
  }

  @InjectedFieldSignature("com.example.todoapp.receiver.BootReceiver.syncManager")
  public static void injectSyncManager(BootReceiver instance, SyncManager syncManager) {
    instance.syncManager = syncManager;
  }
}
