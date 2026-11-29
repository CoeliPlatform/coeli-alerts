package cat.coeli.test.utils

import kotlin.uuid.Uuid

fun testUuid(id: Int): Uuid =
    Uuid.fromLongs(mostSignificantBits = 0, leastSignificantBits = id.toLong())
