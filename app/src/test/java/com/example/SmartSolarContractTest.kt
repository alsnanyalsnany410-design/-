package com.example

import com.example.data.api.ApiResult
import com.example.data.api.SmartSolarApiService
import com.example.data.api.smartSolarMoshi
import com.example.data.repository.SmartSolarRepository
import com.example.ui.state.PasswordValidator
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * End-to-end Retrofit + OkHttp + Moshi contract tests verifying:
 * 1. GET meta/yemen-cities parses `{"ok": true, "data": {"cities": [{"city_name": "صنعاء", "governorate": "أمانة العاصمة"}]}}`
 * 2. POST auth/register sends the exact unmodified 8+ char password (letters, digits, symbols)
 * 3. POST auth/login sends legacy shorter passwords unmodified
 */
class SmartSolarContractTest {

    private fun buildService(interceptor: Interceptor): SmartSolarApiService {
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        return Retrofit.Builder()
            .baseUrl("http://10.134.253.35/smart-solar-234/api/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(smartSolarMoshi))
            .build()
            .create(SmartSolarApiService::class.java)
    }

    private fun jsonResponse(request: okhttp3.Request, code: Int, json: String): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code == 200) "OK" else "ERR")
            .header("Content-Type", "application/json")
            .body(json.toResponseBody("application/json; charset=utf-8".toMediaType()))
            .build()

    @Test
    fun `GET meta yemen-cities reads data cities with city_name and governorate`() = runTest {
        var capturedPath = ""
        val service = buildService { chain ->
            capturedPath = chain.request().url.encodedPath
            jsonResponse(
                chain.request(),
                200,
                """
                {
                  "ok": true,
                  "data": {
                    "cities": [
                      { "city_name": "صنعاء", "governorate": "أمانة العاصمة" },
                      { "city_name": "عدن", "governorate": "عدن" },
                      { "city_name": "تعز", "governorate": "تعز" }
                    ]
                  }
                }
                """.trimIndent(),
            )
        }

        val resp = service.getYemenCities()
        assertEquals("/smart-solar-234/api/meta/yemen-cities", capturedPath)
        assertTrue(resp.isSuccessful)
        val body = resp.body()!!
        assertEquals(true, body.ok)
        assertTrue(body.isRequestSuccessful)
        val cities = body.data!!.cities
        assertEquals(3, cities.size)
        assertEquals("صنعاء", cities[0].displayName)
        assertEquals("أمانة العاصمة", cities[0].governorateDisplay)
    }

    @Test
    fun `POST auth register sends unmodified 8 plus char password with letters digits and symbols`() = runTest {
        val rawPassword = " Solar@2026!# "
        assertTrue(PasswordValidator.isValidRegistrationPassword(rawPassword))
        var capturedJson = ""
        val service = buildService { chain ->
            val buffer = Buffer()
            chain.request().body!!.writeTo(buffer)
            capturedJson = buffer.readUtf8()
            jsonResponse(
                chain.request(),
                200,
                """
                {
                  "ok": true,
                  "data": {
                    "token": "tok_test_123",
                    "user": {
                      "id": 10,
                      "full_name": "أحمد محمد",
                      "email": "ahmed@example.com",
                      "user_type": "customer",
                      "city": "صنعاء",
                      "status": "active"
                    }
                  }
                }
                """.trimIndent(),
            )
        }

        val resp = service.registerCustomer(
            com.example.data.api.RegisterCustomerRequest(
                fullName = "أحمد محمد",
                email = "ahmed@example.com",
                phone = "777123456",
                password = rawPassword,
                city = "صنعاء",
                address = "شارع حدة",
                deviceName = "TestDevice",
            )
        )
        assertTrue(resp.isSuccessful)
        val sent = smartSolarMoshi.adapter(com.example.data.api.RegisterCustomerRequest::class.java)
            .fromJson(capturedJson)!!
        assertEquals(rawPassword, sent.password)
        assertEquals("صنعاء", sent.city)
    }

    @Test
    fun `POST auth login sends legacy short password unmodified`() = runTest {
        val legacyPassword = "123456"
        assertEquals(null, PasswordValidator.validateLoginPassword(legacyPassword))
        var capturedJson = ""
        val service = buildService { chain ->
            val buffer = Buffer()
            chain.request().body!!.writeTo(buffer)
            capturedJson = buffer.readUtf8()
            jsonResponse(
                chain.request(),
                200,
                """
                {
                  "ok": true,
                  "data": {
                    "token": "tok_legacy",
                    "user": { "id": 1, "email": "old@example.com", "user_type": "customer", "status": "active" }
                  }
                }
                """.trimIndent(),
            )
        }

        val resp = service.login(
            com.example.data.api.LoginRequest(
                email = "old@example.com",
                password = legacyPassword,
                deviceName = "TestDevice",
            )
        )
        assertTrue(resp.isSuccessful)
        val sent = smartSolarMoshi.adapter(com.example.data.api.LoginRequest::class.java)
            .fromJson(capturedJson)!!
        assertEquals(legacyPassword, sent.password)
    }
}
