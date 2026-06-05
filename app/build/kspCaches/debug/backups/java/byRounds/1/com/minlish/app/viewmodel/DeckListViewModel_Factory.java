package com.minlish.app.viewmodel;

import com.minlish.app.data.repository.DeckRepository;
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
public final class DeckListViewModel_Factory implements Factory<DeckListViewModel> {
  private final Provider<DeckRepository> deckRepoProvider;

  public DeckListViewModel_Factory(Provider<DeckRepository> deckRepoProvider) {
    this.deckRepoProvider = deckRepoProvider;
  }

  @Override
  public DeckListViewModel get() {
    return newInstance(deckRepoProvider.get());
  }

  public static DeckListViewModel_Factory create(Provider<DeckRepository> deckRepoProvider) {
    return new DeckListViewModel_Factory(deckRepoProvider);
  }

  public static DeckListViewModel newInstance(DeckRepository deckRepo) {
    return new DeckListViewModel(deckRepo);
  }
}
