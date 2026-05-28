package com.example.jensenkotlinapp.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorMessageMapperTest {
    @Test
    fun `Network maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Network())
        assertEquals("网络连接异常，请稍后重试", message)
    }

    @Test
    fun `Server maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Server(code = 500))
        assertEquals("服务器异常，请稍后重试", message)
    }

    @Test
    fun `Unauthorized maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Unauthorized())
        assertEquals("登录状态已失效，请重新登录", message)
    }

    @Test
    fun `Forbidden maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Forbidden())
        assertEquals("暂无权限访问该内容", message)
    }

    @Test
    fun `NotFound maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.NotFound())
        assertEquals("未找到相关内容", message)
    }

    @Test
    fun `Validation maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Validation())
        assertEquals("输入内容不符合要求", message)
    }

    @Test
    fun `Business maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Business())
        assertEquals("操作暂时无法完成", message)
    }

    @Test
    fun `Serialization maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Serialization())
        assertEquals("数据解析失败，请稍后重试", message)
    }

    @Test
    fun `SessionExpired maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.SessionExpired())
        assertEquals("登录已过期，请重新登录", message)
    }

    @Test
    fun `Unknown maps to default message`() {
        val message = ErrorMessageMapper.toUserMessage(AppError.Unknown())
        assertEquals("发生未知错误，请稍后重试", message)
    }

    @Test
    fun `custom message has priority over default`() {
        val message =
            ErrorMessageMapper.toUserMessage(
                AppError.Business(message = "自定义错误信息"),
            )
        assertEquals("自定义错误信息", message)
    }
}
