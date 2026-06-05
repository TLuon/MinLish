package com.minlish.app.viewmodel;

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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<DeckRepository> deckRepoProvider;

  private final Provider<WordRepository> wordRepoProvider;

  public HomeViewModel_Factory(Provider<DeckRepository> deckRepoProvider,
      Provider<WordRepository> wordRepoProvider) {
    this.deckRepoProvider = deckRepoProvider;
    this.wordRepoProvider = wordRepoProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(deckRepoProvider.get(), wordRepoProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<DeckRepository> deckRepoProvider,
      Provider<WordRepository> wordRepoProvider) {
    return new HomeViewModel_Factory(deckRepoProvider, wordRepoProvider);
  }

  public static HomeViewModel newInstance(DeckRepository deckRepo, WordRepository wordRepo) {
    return new HomeViewModel(deckRepo, wordRepo);
  }
}
