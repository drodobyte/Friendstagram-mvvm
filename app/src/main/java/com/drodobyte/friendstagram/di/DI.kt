package com.drodobyte.friendstagram.di

import android.content.Context
import com.drodobyte.friendstagram.data.external.ConnectionsVisitor
import com.drodobyte.friendstagram.data.parser.InstagramDataParser
import com.drodobyte.friendstagram.data.repository.InstagramRepositoryImpl
import com.drodobyte.friendstagram.domain.usecase.ImportUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase
import com.drodobyte.friendstagram.ui.dashboard.DashboardViewModel
import com.drodobyte.friendstagram.ui.snapshot.SnapshotViewModel

class DI(private val context: Context) {

    private val db by lazy { Factory.appDatabase(context) }
    private val repo by lazy { InstagramRepositoryImpl(db.instagramDao()) }

    val dashboardViewModel by lazy {
        DashboardViewModel(
            importUseCase = ImportUseCase(
                repo = repo,
                visitor = ConnectionsVisitor(context),
                parser = InstagramDataParser()
            ),
            stats = StatsUseCase(),
            repository = repo
        )
    }

    val snapshotViewModel by lazy {
        SnapshotViewModel(
            repo = repo,
            useCase = StatsUseCase()
        )
    }
}
