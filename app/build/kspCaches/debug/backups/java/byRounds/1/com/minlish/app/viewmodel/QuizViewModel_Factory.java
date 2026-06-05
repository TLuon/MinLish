package com.minlish.app.viewmodel;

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
public final class QuizViewModel_Factory implements Factory<QuizViewModel> {
  private final Provider<WordRepository> wordRepoProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public QuizViewModel_Factory(Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.wordRepoProvider = wordRepoProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public QuizViewModel get() {
    return newInstance(wordRepoProvider.get(), savedStateHandleProvider.get());
  }

  public static QuizViewModel_Factory create(Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new QuizViewModel_Factory(wordRepoProvider, savedStateHandleProvider);
  }

  public static QuizViewModel newInstance(WordRepository wordRepo,
      SavedStateHandle savedStateHandle) {
    return new QuizViewModel(wordRepo, savedStateHandle);
  }
}
