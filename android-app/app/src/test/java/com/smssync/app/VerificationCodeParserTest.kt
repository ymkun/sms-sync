package com.smssync.app

import org.junit.Test
import org.junit.Assert.*

class VerificationCodeParserTest {

    // ========== 基本验证码格式测试 ==========
    
    @Test
    fun testParse_withVerificationCode() {
        val content = "【支付宝】验证码123456，5分钟内有效"
        assertEquals("123456", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_withColon() {
        val content = "验证码：654321"
        assertEquals("654321", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_withSpace() {
        val content = "验证码 888888"
        assertEquals("888888", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_withIs() {
        val content = "验证码是123456"
        assertEquals("123456", VerificationCodeParser.parse(content))
    }

    // ========== 不同关键字测试 ==========
    
    @Test
    fun testParse_dynamicCode() {
        val content = "动态码：666666"
        assertEquals("666666", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_loginCode() {
        val content = "登录码：1234"
        assertEquals("1234", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_checkCode() {
        val content = "校验码：8888"
        assertEquals("8888", VerificationCodeParser.parse(content))
    }

    // ========== 验证码位数测试 ==========
    
    @Test
    fun testParse_4DigitCode() {
        val content = "验证码1234"
        assertEquals("1234", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_5DigitCode() {
        val content = "验证码12345"
        assertEquals("12345", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_6DigitCode() {
        val content = "验证码123456"
        assertEquals("123456", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_7DigitCode() {
        val content = "验证码1234567"
        assertEquals("1234567", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_8DigitCode() {
        val content = "验证码12345678"
        assertEquals("12345678", VerificationCodeParser.parse(content))
    }

    // ========== 边界情况测试 ==========
    
    @Test
    fun testParse_tooShort() {
        val content = "验证码123"
        assertNull(VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_noCode() {
        val content = "【顺丰快递】您的快递已送达"
        assertNull(VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_emptyString() {
        assertNull(VerificationCodeParser.parse(""))
    }

    @Test
    fun testParse_noDigits() {
        val content = "验证码abcdef"
        assertNull(VerificationCodeParser.parse(content))
    }

    // ========== 真实短信场景测试 ==========
    
    @Test
    fun testParse_alipay() {
        val content = "【支付宝】验证码888888，5分钟内有效。切勿泄露给他人。"
        assertEquals("888888", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_bank() {
        val content = "【招商银行】验证码123456，用于登录手机银行，请勿泄露。"
        assertEquals("123456", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_taobao() {
        val content = "【淘宝】验证码1234，请在15分钟内完成验证。"
        assertEquals("1234", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_wechat() {
        val content = "【微信】验证码654321，用于登录微信，请勿泄露。"
        assertEquals("654321", VerificationCodeParser.parse(content))
    }

    // ========== 复杂场景测试 ==========
    
    @Test
    fun testParse_withOtherNumbers() {
        val content = "您尾号1234的账户，验证码567890"
        assertEquals("567890", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_multipleCodes() {
        val content = "验证码123456，备用码654321"
        assertEquals("123456", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_codeAtEnd() {
        val content = "您的验证码是8888"
        assertEquals("8888", VerificationCodeParser.parse(content))
    }

    @Test
    fun testParse_codeAtStart() {
        val content = "123456是您的验证码"
        assertEquals("123456", VerificationCodeParser.parse(content))
    }

    // ========== 应用名称提取测试 ==========

    @Test
    fun testParseWithApp_chineseBracket() {
        val content = "【华为】验证码：762679，用于华为账号登录。请勿转发。"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("762679", result?.code)
        assertEquals("华为", result?.appName)
    }

    @Test
    fun testParseWithApp_englishBracket() {
        val content = "[抖音] 验证码761224，用于手机验证码登录"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("761224", result?.code)
        assertEquals("抖音", result?.appName)
    }

    @Test
    fun testParseWithApp_noAppName() {
        val content = "验证码123456，请勿泄露"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("123456", result?.code)
        assertNull(result?.appName)
    }

    @Test
    fun testParseWithApp_realExample1() {
        val content = "【华为】验证码：762679，用于华为账号登录。请勿转发。"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("762679", result?.code)
        assertEquals("华为", result?.appName)
    }

    @Test
    fun testParseWithApp_realExample2() {
        val content = "【抖音】验证码761224，用于手机验证码登录，5分钟内有效。验证码提供给他人可能导致账号被盗，请勿泄露，谨防被骗。"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("761224", result?.code)
        assertEquals("抖音", result?.appName)
    }

    @Test
    fun testParseWithApp_realExample3() {
        val content = "【深度求索】验证码：412722，有效期 5 分钟，如非本人操作，请忽略。"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("412722", result?.code)
        assertEquals("深度求索", result?.appName)
    }

    @Test
    fun testParseWithApp_alipay() {
        val content = "【支付宝】验证码888888，5分钟内有效。切勿泄露给他人。"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("888888", result?.code)
        assertEquals("支付宝", result?.appName)
    }

    @Test
    fun testParseWithApp_bank() {
        val content = "【招商银行】验证码123456，用于登录手机银行，请勿泄露。"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNotNull(result)
        assertEquals("123456", result?.code)
        assertEquals("招商银行", result?.appName)
    }

    @Test
    fun testParseWithApp_nullResult() {
        val content = "【顺丰快递】您的快递已送达"
        val result = VerificationCodeParser.parseWithApp(content)
        assertNull(result)
    }
}
