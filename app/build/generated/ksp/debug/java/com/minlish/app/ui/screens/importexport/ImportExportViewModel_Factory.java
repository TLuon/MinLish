package com.minlish.app.ui.screens.importexport;

import android.content.Context;
import androidx.lifecycle.SavedStateHandle;
import com.minlish.app.data.repository.WordRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class ImportExportViewModel_Factory implements Factory<ImportExportViewModel> {
  private final Provider<WordRepository> wordRepoProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<Context> ctxProvider;

  public ImportExportViewModel_Factory(Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider, Provider<Context> ctxProvider) {
    this.wordRepoProvider = wordRepoProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.ctxProvider = ctxProvider;
  }

  @Override
  public ImportExportViewModel get() {
    return newInstance(wordRepoProvider.get(), savedStateHandleProvider.get(), ctxProvider.get());
  }

  public static ImportExportViewModel_Factory create(Provider<WordRepository> wordRepoProvider,
      Provider<SavedStateHandle> savedStateHandleProvider, Provider<Context> ctxProvider) {
    return new ImportExportViewModel_Factory(wordRepoProvider, savedStateHandleProvider, ctxProvider);
  }

  public static ImportExportViewModel newInstance(WordRepository wordRepo,
      SavedStateHandle savedStateHandle, Context ctx) {
    return new ImportExportViewModel(wordRepo, savedStateHandle, ctx);
  }
}
