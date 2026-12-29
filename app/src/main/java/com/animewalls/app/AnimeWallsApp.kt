package com.animewalls.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.animewalls.app.util.AppContainer

class AnimeWallsApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader = container.imageLoader
}
