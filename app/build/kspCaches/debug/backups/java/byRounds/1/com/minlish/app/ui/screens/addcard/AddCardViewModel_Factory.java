package com.minlish.app.ui.screens.addcard;

import androidx.lifecycle.SavedStateHandle;
import com.minlish.app.data.repository.WordRepository;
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
public final class AddCardViewModel_Factory implements Factory<AddCardViewModel> {
  private final Provider<WordRepository> wordRepoProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public AddCardViewModel_Factory(Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.wordRepoProvider = wordRepoProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public AddCardViewModel get() {
    return newInstance(wordRepoProvider.get(), savedStateHandleProvider.get());
  }

  public static AddCardViewModel_Factory create(Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new AddCardViewModel_Factory(wordRepoProvider, savedStateHandleProvider);
  }

  public static AddCardViewModel newInstance(WordRepository wordRepo,
      SavedStateHandle savedStateHandle) {
    return new AddCardViewModel(wordRepo, savedStateHandle);
  }
}
