package com.serigalan.kompakt.kit

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf

/** Stack of screens above the first page: opening pushes, back pops, [reset] starts over. */
@Stable
class NavStack<T : Any>(root: T) {
    val stack = mutableStateListOf(root)
    val top: T get() = stack.last()
    val root: T get() = stack.first()
    val depth: Int get() = stack.size

    fun open(screen: T) {
        if (top != screen) stack.add(screen)
    }

    /** Replaces the top screen. */
    fun replace(screen: T) {
        stack[stack.lastIndex] = screen
    }

    fun reset(root: T) {
        stack.clear()
        stack.add(root)
    }

    fun back(): Boolean {
        if (stack.size <= 1) return false
        stack.removeAt(stack.lastIndex)
        return true
    }
}
