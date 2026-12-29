package com.example.ai

data class ToolAction(
    val name: String,
    val description: String,
    val category: String,
    val requiresConfirmation: Boolean = true
)

object ToolRegistry {
    val tools = listOf(
        ToolAction("launch_app", "Open any installed application by name", "Phone Control", false),
        ToolAction("search_contact", "Search phone contacts by name", "Communication", false),
        ToolAction("make_call", "Initiate a phone call to a contact", "Communication", true),
        ToolAction("send_sms", "Send an SMS message", "Communication", true),
        ToolAction("open_whatsapp", "Send a WhatsApp message via official intent", "Communication", true),
        ToolAction("open_settings", "Open Wi-Fi, Bluetooth, Sound, or Display settings", "System", false),
        ToolAction("accessibility_click", "Click a visible screen element via accessibility service", "Automation", true),
        ToolAction("web_search", "Search the web for information", "AI Assistant", false),
        ToolAction("generate_code", "Generate code snippets in Kotlin, Python, React, etc.", "Coding Assistant", false),
        ToolAction("create_reminder", "Save reminders and notes to local memory", "Memory", false)
    )
}
