package com.example.todoapp.di;

import android.content.Context;
import com.example.todoapp.data.network.NetworkManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AppModule_ProvideNetworkManagerFactory implements Factory<NetworkManager> {
  private final Provider<Context> contextProvider;

  public AppModule_ProvideNetworkManagerFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public NetworkManager get() {
    return provideNetworkManager(contextProvider.get());
  }

  public static AppModule_ProvideNetworkManagerFactory create(Provider<Context> contextProvider) {
    return new AppModule_ProvideNetworkManagerFactory(contextProvider);
  }

  public static NetworkManager provideNetworkManager(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideNetworkManager(context));
  }
}
