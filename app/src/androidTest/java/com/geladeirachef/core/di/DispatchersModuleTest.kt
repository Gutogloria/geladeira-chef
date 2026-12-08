package com.geladeirachef.core.di

import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DispatchersModuleTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    @IoDispatcher
    lateinit var ioDispatcher: CoroutineDispatcher

    @Inject
    @DefaultDispatcher
    lateinit var defaultDispatcher: CoroutineDispatcher

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun ioDispatcherEhDispatchersIo() {
        assertSame(Dispatchers.IO, ioDispatcher)
    }

    @Test
    fun defaultDispatcherEhDispatchersDefault() {
        assertSame(Dispatchers.Default, defaultDispatcher)
    }
}
