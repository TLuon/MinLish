package com.minlish.app.viewmodel;

import androidx.lifecycle.SavedStateHandle;
import com.minlish.app.data.repository.DeckRepository;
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
public final class DeckDetailViewModel_Factory implements Factory<DeckDetailViewModel> {
  private final Provider<DeckRepository> deckRepoProvider;

  private final Provider<WordRepository> wordRepoProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public DeckDetailViewModel_Factory(Provider<DeckRepository> deckRepoProvider,
      Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.deckRepoProvider = deckRepoProvider;
    this.wordRepoProvider = wordRepoProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public DeckDetailViewModel get() {
    return newInstance(deckRepoProvider.get(), wordRepoProvider.get(), savedStateHandleProvider.get());
  }

  public static DeckDetailViewModel_Factory create(Provider<DeckRepository> deckRepoProvider,
      Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new DeckDetailViewModel_Factory(deckRepoProvider, wordRepoProvider, savedStateHandleProvider);
  }

  public static DeckDetailViewModel newInstance(DeckRepository deckRepo, WordRepository wordRepo,
      SavedStateHandle savedStateHandle) {
    return new DeckDetailViewModel(deckRepo, wordRepo, savedStateHandle);
  }
}
