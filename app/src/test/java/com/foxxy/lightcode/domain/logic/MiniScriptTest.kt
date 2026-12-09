package com.foxxy.lightcode.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniScriptTest {

    @Test
    fun variablesArithmeticAndPrintWork() {
        val result = MiniScript.run(
            """
            let skor = 80
            let bonus = 5
            print "Total: " + (skor + bonus)
            """.trimIndent(),
        )
        assertNull(result.error)
        assertEquals(listOf("Total: 85"), result.output)
        assertTrue(result.steps > 0)
    }

    @Test
    fun conditionsChooseTheCorrectBranch() {
        val passed = MiniScript.run(
            """
            let nilai = 88
            if nilai >= 80 {
                print "lulus"
            } else {
                print "belum"
            }
            """.trimIndent(),
        )
        val failed = MiniScript.run(
            """
            let nilai = 40
            if nilai >= 80 {
                print "lulus"
            } else {
                print "belum"
            }
            """.trimIndent(),
        )
        assertEquals(listOf("lulus"), passed.output)
        assertEquals(listOf("belum"), failed.output)
    }

    @Test
    fun whileLoopRunsUntilConditionIsFalse() {
        val result = MiniScript.run(
            """
            let i = 1
            let total = 0
            while i <= 4 {
                total = total + i
                i = i + 1
            }
            print total
            """.trimIndent(),
        )
        assertNull(result.error)
        assertEquals(listOf("10"), result.output)
    }

    @Test
    fun functionsSupportParametersAndReturn() {
        val result = MiniScript.run(
            """
            function kali(a, b) {
                return a * b
            }
            print kali(6, 7)
            """.trimIndent(),
        )
        assertNull(result.error)
        assertEquals(listOf("42"), result.output)
    }

    @Test
    fun divisionByZeroProducesFriendlyError() {
        val result = MiniScript.run("print 10 / 0")
        assertNotNull(result.error)
        assertTrue(result.error!!.contains("nol", ignoreCase = true))
        assertNotNull(result.errorLine)
    }

    @Test
    fun unknownVariableProducesError() {
        val result = MiniScript.run("print missingValue")
        assertNotNull(result.error)
        assertTrue(result.error!!.contains("missingValue"))
    }

    @Test
    fun stepLimitStopsInfiniteLoop() {
        val result = MiniScript.run(
            """
            while true {
            }
            """.trimIndent(),
            maxSteps = 200,
        )
        assertNotNull(result.error)
        assertTrue(result.error!!.contains("Batas eksekusi"))
    }

    @Test
    fun listAndIndexingWork() {
        val result = MiniScript.run(
            """
            let angka = [3, 5, 8]
            print angka[0] + angka[2]
            """.trimIndent(),
        )
        assertNull(result.error)
        assertEquals(listOf("11"), result.output)
    }

    @Test
    fun sandboxHasNoFilesystemAccess() {
        val result = MiniScript.run(
            """
            let f = open("/etc/passwd")
            print f
            """.trimIndent(),
        )
        assertNotNull(result.error)
    }
}
