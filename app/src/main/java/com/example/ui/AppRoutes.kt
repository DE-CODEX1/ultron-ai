package com.example.ui

enum class AppScreen(val title: String, val isMainTab: Boolean = false) {
    Splash("Ultron AI"),

    // Phase 1: Setup Wizard (Screens 1 - 4)
    SetupStep1("Set up Ultron AI"),
    SetupStep2("Let Ultron AI use your phone"),
    SetupStep3("Keep Ultron AI alive"),

    // Phase 2: Core Assistant Screens (Screens 5 - 8)
    Home("Ultron AI", isMainTab = true),
    Chat("Chat", isMainTab = true),
    Features("Features", isMainTab = true),
    Memories("Tasks", isMainTab = true),
    Settings("Settings", isMainTab = true),
    Scanner("Scanner"),

    // Phase 3: Drawer & Global Rules (Screens 9 - 11 + Productivity/System)
    UltronHome("Ultron AI Home"),
    Markets("Market Watchlist"),
    Marketing("Marketing"),
    Documents("Files & Documents"),
    WebsiteCoding("Website / Coding"),
    StudyWhiteboard("Whiteboard"),
    DeepResearch("Deep Research"),
    LiveGameCommentary("Game Commentary"),
    PictureStudio("Image Studio"),
    SmartHome("Smart Home"),
    RoutineBuilder("Teach ULTRON"),
    LandingPage("ULTRON Showcase"),
    Rules("Ultron AI Rules"),
    PcPhone("PC ⇄ Phone"),
    PrivacyPolicy("Privacy Policy"),
    About("About"),
    Upgrade("Pricing & License"),
    Notifications("Notifications"),

    // Phase 4: Settings Hub & Profiles (Screens 12 - 16)
    PersonalSettings("Personal"),

    // Phase 5: Assistant Persona & Voice (Screens 17 - 22)
    UltronConfig("Ultron AI"),

    // Phase 6: Skills, Sub-agents & Integrations (Screens 23 - 30)
    Skills("Skills"),
    SubAgents("Sub-agents"),
    EmailSettings("Email"),
    GroupsReports("Groups & reports"),
    SocialMedia("Social media"),
    Connectors("Connectors"),
    Backup("Backup"),
    Advanced("Advanced"),
    OverlayWidget("Overlay & Widget"),
    OptionalIntegrations("Optional")
}
