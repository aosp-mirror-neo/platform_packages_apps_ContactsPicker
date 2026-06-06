/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.contactspicker.data.model

/**
 * The default header symbol used by Contacts Provider (CP2) for contacts whose display names start
 * with non-alphanumeric characters.
 */
const val ELLIPSE_HEADER_SYMBOL = "\u2026"

/** A sealed class to represent the key for each section of the contacts list. */
sealed interface SectionKey {

    /** Unique ID used for LazyColumn keys to prevent collisions */
    val uniqueId: String

    /** Represents the favorite section of the contacts list. Comes at the top of the list. */
    data object FavoriteSection : SectionKey {
        override val uniqueId = "fav"
    }

    /** Represents a section of the contacts list with a string header. */
    @JvmInline
    value class StringKey(val header: String) : SectionKey {
        override val uniqueId
            get() = "string_$header"
    }
}
