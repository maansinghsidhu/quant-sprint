import os
locales = ["en-US", "es-ES", "pt-BR", "fr-FR", "de-DE", "it-IT", "ja-JP", "ko-KR", "zh-CN", "hi-IN", "id", "tr-TR", "ar"]
base_dir = r"D:\App Factory\apps\quant-sprint\fastlane\metadata\android"

metadata_en = {
    "title.txt": "QuantSprint: Case Mental Math",
    "short_description.txt": "Lightning-fast mental math speed drills, % delta & Fermi market sizing terminal.",
    "full_description.txt": "QuantSprint is the ultimate zero-lag mental math, percentage delta, and case-interview market-sizing studio designed for consultants, investment bankers, quants, and high-achieving professionals.\n\nMaster high-frequency arithmetic through our Swiss Financial Terminal interface, featuring a custom tactile zero-latency numeric keypad, live response time sparklines, and adaptive bottleneck analytics.",
    "changelogs/10000.txt": "Initial release of QuantSprint: ultra-fast mental math sprints, Fermi market sizing trees, and Gemini AI coaching."
}

os.makedirs(base_dir, exist_ok=True)

for locale in locales:
    loc_dir = os.path.join(base_dir, locale)
    os.makedirs(loc_dir, exist_ok=True)
    changelog_dir = os.path.join(loc_dir, "changelogs")
    os.makedirs(changelog_dir, exist_ok=True)

    t = metadata_en["title.txt"]
    s = metadata_en["short_description.txt"]
    f = metadata_en["full_description.txt"]
    c = metadata_en["changelogs/10000.txt"]

    with open(os.path.join(loc_dir, "title.txt"), "w", encoding="utf-8") as file:
        file.write(t)
    with open(os.path.join(loc_dir, "short_description.txt"), "w", encoding="utf-8") as file:
        file.write(s)
    with open(os.path.join(loc_dir, "full_description.txt"), "w", encoding="utf-8") as file:
        file.write(f)
    with open(os.path.join(changelog_dir, "10000.txt"), "w", encoding="utf-8") as file:
        file.write(c)

print("SUCCESS")
