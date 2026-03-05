package com.smssync.app

data class ParseResult(
    val code: String,
    val appName: String?
)

object VerificationCodeParser {
    private val keywordPatterns = listOf(
        "验证码", "动态码", "登录码", "校验码"
    )

    fun parse(content: String): String? {
        return parseWithApp(content)?.code
    }

    fun parseWithApp(content: String): ParseResult? {
        for (keyword in keywordPatterns) {
            val code = extractCodeAfterKeyword(content, keyword)
            if (code != null) {
                val appName = extractAppName(content)
                return ParseResult(code, appName)
            }
        }
        
        val code = extractGenericCode(content)
        if (code != null) {
            val appName = extractAppName(content)
            return ParseResult(code, appName)
        }
        return null
    }

    private fun extractAppName(content: String): String? {
        val chineseBracketPattern = Regex("""【(.+?)】""")
        val chineseMatch = chineseBracketPattern.find(content)
        if (chineseMatch != null) {
            return chineseMatch.groupValues[1].trim()
        }
        
        val englishBracketPattern = Regex("""\[(.+?)\]""")
        val englishMatch = englishBracketPattern.find(content)
        if (englishMatch != null) {
            return englishMatch.groupValues[1].trim()
        }
        
        return null
    }

    private fun extractCodeAfterKeyword(content: String, keyword: String): String? {
        val index = content.indexOf(keyword)
        if (index == -1) return null
        
        val afterKeyword = content.substring(index + keyword.length)
        val digits = extractLeadingDigits(afterKeyword)
        
        if (digits != null && digits.length in 4..8) {
            return digits
        }
        return null
    }

    private fun extractGenericCode(content: String): String? {
        val digitPattern = Regex("""(\d{4,8})""")
        val matches = digitPattern.findAll(content)
        
        for (match in matches) {
            val code = match.value
            val startIndex = match.range.first
            val endIndex = match.range.last
            
            if (startIndex > 0 && content[startIndex - 1].isDigit()) continue
            if (endIndex < content.length - 1 && content[endIndex + 1].isDigit()) continue
            
            return code
        }
        
        return null
    }

    private fun extractLeadingDigits(text: String): String? {
        val sb = StringBuilder()
        for (char in text) {
            if (char.isDigit()) {
                sb.append(char)
                if (sb.length >= 8) break
            } else if (sb.isNotEmpty()) {
                break
            }
        }
        return if (sb.isNotEmpty()) sb.toString() else null
    }
}
