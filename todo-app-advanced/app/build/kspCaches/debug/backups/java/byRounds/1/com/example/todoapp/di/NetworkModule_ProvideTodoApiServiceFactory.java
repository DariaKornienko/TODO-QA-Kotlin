package com.example.todoapp.di;

import com.example.todoapp.data.api.TodoApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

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
public final class NetworkModule_ProvideTodoApiServiceFactory implements Factory<TodoApiService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideTodoApiServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public TodoApiService get() {
    return provideTodoApiService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideTodoApiServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideTodoApiServiceFactory(retrofitProvider);
  }

  public static TodoApiService provideTodoApiService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideTodoApiService(retrofit));
  }
}
