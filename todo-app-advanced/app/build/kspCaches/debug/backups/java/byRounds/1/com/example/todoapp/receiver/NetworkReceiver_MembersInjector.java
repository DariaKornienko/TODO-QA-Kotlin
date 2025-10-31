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
public final class NetworkReceiver_MembersInjector implements MembersInjector<NetworkReceiver> {
  private final Provider<SyncManager> syncManagerProvider;

  public NetworkReceiver_MembersInjector(Provider<SyncManager> syncManagerProvider) {
    this.syncManagerProvider = syncManagerProvider;
  }

  public static MembersInjector<NetworkReceiver> create(Provider<SyncManager> syncManagerProvider) {
    return new NetworkReceiver_MembersInjector(syncManagerProvider);
  }

  @Override
  public void injectMembers(NetworkReceiver instance) {
    injectSyncManager(instance, syncManagerProvider.get());
  }

  @InjectedFieldSignature("com.example.todoapp.receiver.NetworkReceiver.syncManager")
  public static void injectSyncManager(NetworkReceiver instance, SyncManager syncManager) {
    instance.syncManager = syncManager;
  }
}
