package com.example.fundaciontextil.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import com.russhwolf.settings.SettingsInitializer
import com.example.fundaciontextil.data.repository.*
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before

@OptIn(ExperimentalCoroutinesApi::class)
abstract class SupabaseViewModelTest {
    protected val dispatcher = StandardTestDispatcher()

    @Before
    fun prepareViewModelTest() {
        Dispatchers.setMain(dispatcher)
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread() = true
        })
        val context = mockk<Context>(relaxed = true)
        every { context.applicationContext } returns context
        every { context.packageName } returns "com.example.fundaciontextil.test"
        every { context.getSharedPreferences(any(), any()) } returns mockk<SharedPreferences>(relaxed = true)
        SettingsInitializer().create(context)
        mockkConstructor(AdministradorRepositoryRemote::class)
        mockkConstructor(EmprendimientoRepositoryRemote::class)
        mockkConstructor(StorageRepositoryRemote::class)
        mockkConstructor(FotoProductoRepositoryRemote::class)
        mockkConstructor(EmprendedoraRepositoryRemote::class)
        mockkConstructor(ClienteRepositoryRemote::class)
        mockkConstructor(AuthRepositoryRemote::class)
    }

    @After
    fun cleanViewModelTest() {
        Dispatchers.resetMain()
        unmockkAll()
        ArchTaskExecutor.getInstance().setDelegate(null)
    }

    protected fun testApplication(): Application = mockk(relaxed = true)
}
