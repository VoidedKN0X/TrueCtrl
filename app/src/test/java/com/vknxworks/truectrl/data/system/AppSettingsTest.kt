package com.vknxworks.truectrl.data.system

import com.vknxworks.truectrl.data.api.TnJson
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppSettingsTest {
    private val answer = """{"name":"files","custom_app":false,"version":"1.2.0","human_version":"30.0_1.2.0",
        "config":{"port":30027,"release_name":"files","ix_volumes":{},"run_as":{"user":568}},
        "version_details":{"schema":{"groups":[{"name":"Network"}],"questions":[
          {"variable":"port","label":"Port","group":"Network","schema":{"type":"int","min":1}},
          {"variable":"cert","label":"Certificate","group":"Network","schema":{"type":"int","null":true,"show_if":[["port","=",443]]}},
          {"variable":"title","label":"Title","group":"Network","schema":{"type":"string","default":"Home"}}]}}}"""

    @Test
    fun `reads the form and the values the app runs with`() {
        val s = AppSettings.from(TnJson.parseToJsonElement(answer))!!
        assertEquals("30.0_1.2.0", s.version)
        val values = AppForm.initialValues(s.schema, s.config)
        assertEquals(JsonPrimitive(30027), values["port"])
        assertEquals("a question the app has no value for yet starts with its default", JsonPrimitive("Home"), values["title"])
    }

    @Test
    fun `sends only the form's own visible answers`() {
        val s = AppSettings.from(TnJson.parseToJsonElement(answer))!!
        val questions = AppQuestion.parseList(s.schema["questions"])
        val sent = AppForm.answers(questions, AppForm.initialValues(s.schema, s.config))
        assertEquals(setOf("port", "title"), sent.keys)
    }

    @Test
    fun `a custom app or an answer without a schema has no form`() {
        assertNull(AppSettings.from(TnJson.parseToJsonElement(answer.replace("\"custom_app\":false", "\"custom_app\":true"))))
        assertNull(AppSettings.from(TnJson.parseToJsonElement("""{"name":"files","config":{}}""")))
        assertNull(AppSettings.from(JsonObject(emptyMap())))
    }
}
