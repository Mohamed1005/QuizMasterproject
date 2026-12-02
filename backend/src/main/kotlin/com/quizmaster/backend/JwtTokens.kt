package com.quizmaster.backend

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.time.Instant
import java.util.Date

// JWT authentication is required by the project sheet and is not included in the supplied labs.
object JwtTokens {
    private lateinit var secret: String
    private const val issuer = "quizmaster-api"
    fun configure(value: String) { secret = value }
    fun create(user: UserDto): String = JWT.create()
        .withIssuer(issuer)
        .withClaim("uid", user.id)
        .withClaim("role", user.role)
        .withExpiresAt(Date.from(Instant.now().plusSeconds(12 * 60 * 60L)))
        .sign(Algorithm.HMAC256(secret))
    fun verifier() = JWT.require(Algorithm.HMAC256(secret)).withIssuer(issuer).build()
}
