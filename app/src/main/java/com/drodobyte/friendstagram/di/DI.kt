package com.drodobyte.friendstagram.di

import android.content.Context
import com.drodobyte.friendstagram.data.parser.InstagramDataParser
import com.drodobyte.friendstagram.data.repository.InstagramRepositoryImpl
import com.drodobyte.friendstagram.domain.usecase.AddSnapshotUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase
import com.drodobyte.friendstagram.ui.dashboard.DashboardViewModel
import com.drodobyte.friendstagram.ui.snapshot.SnapshotViewModel

class DI(private val context: Context) {

    private val db by lazy { Factory.appDatabase(context) }
    private val repo by lazy { InstagramRepositoryImpl(db.instagramDao()) }

    fun dashboardViewModel() =
        DashboardViewModel(
            addSnapshot = AddSnapshotUseCase(repo, InstagramDataParser()),
            stats = StatsUseCase(),
            repository = repo
        )

    fun snapshotViewModel() =
        SnapshotViewModel(
            repo = repo,
            useCase = StatsUseCase()
        )
}
