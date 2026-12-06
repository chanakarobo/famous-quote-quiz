package com.flatrock.famousquotequiz.data.mapper

import com.flatrock.famousquotequiz.data.remote.dto.UserDto
import com.flatrock.famousquotequiz.domain.model.User

internal fun UserDto.toDomain(): User = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
)
