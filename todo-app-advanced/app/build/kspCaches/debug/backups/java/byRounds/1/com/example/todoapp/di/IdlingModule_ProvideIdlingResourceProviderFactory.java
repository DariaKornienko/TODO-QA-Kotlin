package com.example.todoapp.di;

import com.example.todoapp.core.idling.IdlingResourceProvider;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class IdlingModule_ProvideIdlingResourceProviderFactory implements Factory<IdlingResourceProvider> {
  @Override
  public IdlingResourceProvider get() {
    return provideIdlingResourceProvider();
  }

  public static IdlingModule_ProvideIdlingResourceProviderFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static IdlingResourceProvider provideIdlingResourceProvider() {
    return Preconditions.checkNotNullFromProvides(IdlingModule.INSTANCE.provideIdlingResourceProvider());
  }

  private static final class InstanceHolder {
    private static final IdlingModule_ProvideIdlingResourceProviderFactory INSTANCE = new IdlingModule_ProvideIdlingResourceProviderFactory();
  }
}
