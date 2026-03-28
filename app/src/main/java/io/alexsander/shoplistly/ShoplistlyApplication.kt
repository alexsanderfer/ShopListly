package io.alexsander.shoplistly

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import io.alexsander.shoplistly.data.initializer.DataInitializer
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class ShoplistlyApplication : Application() {
    @Inject
    lateinit var dataInitializer: DataInitializer

    override fun onCreate() {
        super.onCreate()
        MainScope().launch {
            dataInitializer.ensureDefaultCategoriesExist(this@ShoplistlyApplication)
        }
    }
}
