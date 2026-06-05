package com.minlish.app.ui.screens.stats;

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
public final class StatsViewModel_Factory implements Factory<StatsViewModel> {
  private final Provider<WordRepository> wordRepoProvider;

  private final Provider<DeckRepository> deckRepoProvider;

  public StatsViewModel_Factory(Provider<WordRepository> wordRepoProvider,
      Provider<DeckRepository> deckRepoProvider) {
    this.wordRepoProvider = wordRepoProvider;
    this.deckRepoProvider = deckRepoProvider;
  }

  @Override
  public StatsViewModel get() {
    return newInstance(wordRepoProvider.get(), deckRepoProvider.get());
  }

  public static StatsViewModel_Factory create(Provider<WordRepository> wordRepoProvider,
      Provider<DeckRepository> deckRepoProvider) {
    return new StatsViewModel_Factory(wordRepoProvider, deckRepoProvider);
  }

  public static StatsViewModel newInstance(WordRepository wordRepo, DeckRepository deckRepo) {
    return new StatsViewModel(wordRepo, deckRepo);
  }
}
