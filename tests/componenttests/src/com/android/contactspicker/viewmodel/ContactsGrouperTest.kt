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
package com.android.contactspicker.viewmodel

import android.platform.test.annotations.RequiresFlagsEnabled
import android.platform.test.flag.junit.CheckFlagsRule
import android.platform.test.flag.junit.DeviceFlagsValueProvider
import androidx.collection.mutableLongObjectMapOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.contactspicker.data.model.SectionKey.FavoriteSection
import com.android.contactspicker.data.model.SectionKey.StringKey
import com.android.contactspicker.testdata.ContactTestDataFactory
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RequiresFlagsEnabled(android.content.flags.Flags.FLAG_ENABLE_SYSTEM_CONTACTS_PICKER)
@RunWith(AndroidJUnit4::class)
class ContactsGrouperTest {
    @get:Rule val checkFlagsRule: CheckFlagsRule = DeviceFlagsValueProvider.createCheckFlagsRule()

    @Test
    fun availableContactsGroups_emptyList_returnsEmptyMap() {
        val result =
            ContactsGrouper(emptyList(), ContactGroupingMetadata.EMPTY).availableContactsGroups
        assertThat(result).isEmpty()
    }

    @Test
    fun availableContactsGroups_noFavorites_favoriteSectionNotPresent() {
        val alice = ContactTestDataFactory.createDisplayNameContact(1, "Alice", isFavorite = false)
        val metadata =
            ContactGroupingMetadata(mutableLongObjectMapOf<String>().apply { put(1L, "Section 1") })
        val contacts = listOf(alice)
        val contactsGrouper = ContactsGrouper(contacts, metadata)
        val result = contactsGrouper.availableContactsGroups

        assertThat(result.keys).doesNotContain(FavoriteSection)
    }

    @Test
    fun availableContactsGroups_groupsUsingMetadata() {
        val alice = ContactTestDataFactory.createDisplayNameContact(1, "Alice")
        val bob = ContactTestDataFactory.createDisplayNameContact(2, "Bob")
        // Map Alice to Section 1 and Bob to Section 2
        val metadata =
            ContactGroupingMetadata(
                mutableLongObjectMapOf<String>().apply {
                    put(1L, "Section 1")
                    put(2L, "Section 2")
                }
            )

        val contacts = listOf(alice, bob)
        val contactsGrouper = ContactsGrouper(contacts, metadata)
        val result = contactsGrouper.availableContactsGroups

        assertThat(result).hasSize(2)
        assertThat(result[StringKey("Section 1")]).containsExactly(alice)
        assertThat(result[StringKey("Section 2")]).containsExactly(bob)
    }

    @Test
    fun availableContactsGroups_favorites_appearsInFavoriteAndMetadataSections() {
        val alice = ContactTestDataFactory.createDisplayNameContact(1, "Alice", isFavorite = true)
        val bob = ContactTestDataFactory.createDisplayNameContact(2, "Bob", isFavorite = false)
        val metadata =
            ContactGroupingMetadata(
                mutableLongObjectMapOf<String>().apply {
                    put(1L, "Section 1")
                    put(2L, "Section 2")
                }
            )

        val contacts = listOf(alice, bob)
        val contactsGrouper = ContactsGrouper(contacts, metadata)
        val result = contactsGrouper.availableContactsGroups

        assertThat(result).hasSize(3) // Favorite, Section 1, Section 2
        assertThat(result[FavoriteSection]).containsExactly(alice)
        assertThat(result[StringKey("Section 1")]).containsExactly(alice)
        assertThat(result[StringKey("Section 2")]).containsExactly(bob)
    }

    @Test
    fun availableContactsGroups_missingMetadata_groupsByFallbackHeader() {
        val alice = ContactTestDataFactory.createDisplayNameContact(1, "Alice")
        val bob = ContactTestDataFactory.createDisplayNameContact(2, "Bob")
        val metadata =
            ContactGroupingMetadata(
                mutableLongObjectMapOf<String>().apply { put(1L, "Section 1") }
            ) // Missing for Bob

        val contacts = listOf(alice, bob)
        val contactsGrouper = ContactsGrouper(contacts, metadata)
        val result = contactsGrouper.availableContactsGroups

        assertThat(result).hasSize(2)
        assertThat(result[StringKey("Section 1")]).containsExactly(alice)
        assertThat(result[StringKey(FALLBACK_SECTION_HEADER)]).containsExactly(bob)
    }
}
