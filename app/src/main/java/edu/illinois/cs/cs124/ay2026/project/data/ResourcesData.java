package edu.illinois.cs.cs124.ay2026.project.data;

import java.util.Arrays;
import java.util.List;

/** Static catalogue of all mental health resource categories and their items. */
public class ResourcesData {

    public static List<ResourceCategory> getCategories() {
        return Arrays.asList(crisis(), anxiety(), depression(), findTherapist(), selfHelp(), grief());
    }

    public static ResourceCategory getById(int id) {
        for (ResourceCategory c : getCategories()) {
            if (c.id == id) return c;
        }
        return null;
    }

    // ── Categories ────────────────────────────────────────────────────────────

    private static ResourceCategory crisis() {
        return new ResourceCategory(0,
            "Crisis Lines",
            "Immediate support & hotlines",
            "🆘",
            0xFFFF9A9E, 0xFFFF6B6B,
            Arrays.asList(
                new ResourceItem(
                    "988 Suicide & Crisis Lifeline",
                    "Free, confidential support 24/7 for anyone in emotional distress. Call or text.",
                    "988",
                    ResourceItem.Type.PHONE),
                new ResourceItem(
                    "Crisis Text Line",
                    "Text with a trained crisis counselor anytime, day or night.",
                    "741741",
                    ResourceItem.Type.PHONE),
                new ResourceItem(
                    "NAMI Helpline",
                    "Mental health information, support and referrals. Mon–Fri 10 am–10 pm ET.",
                    "18009506264",
                    ResourceItem.Type.PHONE),
                new ResourceItem(
                    "Trevor Project (LGBTQ+)",
                    "Crisis support for LGBTQ+ youth under 25, available 24/7.",
                    "18664887386",
                    ResourceItem.Type.PHONE),
                new ResourceItem(
                    "Veterans Crisis Line",
                    "Confidential crisis support for veterans, service members, and their families.",
                    "18002738255",
                    ResourceItem.Type.PHONE)
            )
        );
    }

    private static ResourceCategory anxiety() {
        return new ResourceCategory(1,
            "Anxiety & Stress",
            "Tools, guides & organizations",
            "🫁",
            0xFFBFDBFE, 0xFF60A5FA,
            Arrays.asList(
                new ResourceItem(
                    "Anxiety & Depression Assoc. of America",
                    "Therapist finder, self-help resources, and the latest research on anxiety disorders.",
                    "https://adaa.org",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "NIMH — Anxiety Disorders",
                    "National Institute of Mental Health overview of anxiety disorders, symptoms, and treatment.",
                    "https://www.nimh.nih.gov/health/topics/anxiety-disorders",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "MindShift CBT",
                    "Free app using CBT strategies to help manage anxiety. iOS & Android.",
                    "https://www.anxietycanada.com/resources/mindshift-cbt",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "Headspace — Stress & Anxiety",
                    "Guided meditations and breathing exercises specifically for stress reduction.",
                    "https://www.headspace.com/meditation/anxiety",
                    ResourceItem.Type.URL)
            )
        );
    }

    private static ResourceCategory depression() {
        return new ResourceCategory(2,
            "Depression",
            "Understanding & managing depression",
            "💙",
            0xFFC4B5FD, 0xFF8B5CF6,
            Arrays.asList(
                new ResourceItem(
                    "NAMI — Depression",
                    "Comprehensive guide to depression: types, symptoms, treatments, and how to help others.",
                    "https://www.nami.org/About-Mental-Illness/Mental-Health-Conditions/Depression",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "NIMH — Depression",
                    "Research-backed information on depression signs, risk factors, and treatments.",
                    "https://www.nimh.nih.gov/health/topics/depression",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "HelpGuide — Depression",
                    "Practical tips for dealing with depression, including self-help strategies and when to seek help.",
                    "https://www.helpguide.org/articles/depression/depression-symptoms-and-warning-signs.htm",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "MoodPath",
                    "Mental health companion app that helps you understand your emotional patterns over time.",
                    "https://moodpath.com",
                    ResourceItem.Type.URL)
            )
        );
    }

    private static ResourceCategory findTherapist() {
        return new ResourceCategory(3,
            "Find a Therapist",
            "Directories & affordable options",
            "🧠",
            0xFFA7F3D0, 0xFF34D399,
            Arrays.asList(
                new ResourceItem(
                    "Psychology Today — Therapist Finder",
                    "Search thousands of licensed therapists by location, specialty, and insurance.",
                    "https://www.psychologytoday.com/us/therapists",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "SAMHSA Treatment Locator",
                    "Find mental health treatment facilities and programs across the United States.",
                    "https://findtreatment.samhsa.gov",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "Open Path Collective",
                    "Affordable in-person and online therapy sessions ($30–$80) for those in financial need.",
                    "https://openpathcollective.org",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "7 Cups — Online Therapy",
                    "Low-cost online therapy and free peer support from trained volunteer listeners.",
                    "https://www.7cups.com",
                    ResourceItem.Type.URL)
            )
        );
    }

    private static ResourceCategory selfHelp() {
        return new ResourceCategory(4,
            "Self-Help Tools",
            "Apps, exercises & guided support",
            "🌱",
            0xFFFDE68A, 0xFFF59E0B,
            Arrays.asList(
                new ResourceItem(
                    "Headspace",
                    "Guided meditation and mindfulness for stress, sleep, and focus. Free trial available.",
                    "https://www.headspace.com",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "Woebot",
                    "AI-powered mental health companion using CBT techniques to support your emotional health.",
                    "https://woebothealth.com",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "Insight Timer",
                    "Free app with thousands of guided meditations, sleep music, and talks from mindfulness teachers.",
                    "https://insighttimer.com",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "Calm",
                    "Guided meditations, sleep stories, breathing programs, and stretching exercises.",
                    "https://www.calm.com",
                    ResourceItem.Type.URL)
            )
        );
    }

    private static ResourceCategory grief() {
        return new ResourceCategory(5,
            "Grief & Loss",
            "Support through loss and healing",
            "🕊️",
            0xFFFBCFE8, 0xFFF472B6,
            Arrays.asList(
                new ResourceItem(
                    "What's Your Grief",
                    "Education and resources for grief and bereavement. Articles, podcasts, and courses.",
                    "https://whatsyourgrief.com",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "GriefShare",
                    "Find a local grief support group near you. Help for those grieving the death of a loved one.",
                    "https://www.griefshare.org",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "The Dinner Party",
                    "Community for people in their 20s–30s who have experienced loss. Local and virtual support.",
                    "https://www.thedinnerparty.org",
                    ResourceItem.Type.URL),
                new ResourceItem(
                    "National Alliance for Grieving Children",
                    "Resources for children, teens, and families navigating grief and loss.",
                    "https://childrengrieve.org",
                    ResourceItem.Type.URL)
            )
        );
    }

    private ResourcesData() {}
}
