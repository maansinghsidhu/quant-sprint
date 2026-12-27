import os
locales = ["en-US", "es-ES", "pt-BR", "fr-FR", "de-DE", "it-IT", "ja-JP", "ko-KR", "zh-CN", "hi-IN", "id", "tr-TR", "ar"]
base_dir = r"D:\App Factory\apps\quant-sprint\fastlane\metadata\android"

metadata_en = {
    "title.txt": "QuantSprint: Case Mental Math",
    "short_description.txt": "Lightning-fast mental math speed drills, % delta & Fermi market sizing terminal.",
    "full_description.txt": """QuantSprint is the ultimate zero-lag mental math, percentage delta, and case-interview market-sizing studio designed for consultants, investment bankers, quants, and high-achieving professionals.

Master high-frequency arithmetic through our Swiss Financial Terminal interface, featuring a custom tactile zero-latency numeric keypad, live response time sparklines, and adaptive bottleneck analytics.

KEY FEATURES:
• Zero-Lag Mental Math Arena: Zetamac-style arithmetic drills, percentage changes, CAGR growth rates, and fraction-to-decimal conversions with sub-millisecond precision.
• Custom Tactile Keypad: Engineered for rapid-fire entry with haptic feedback and instant auto-submit on exact match.
• Fermi Market-Sizing Tree: Structured top-down and bottom-up market estimation workbooks with automated unit-balancing validation.
• AI Case Coach & Bottleneck Diagnostics: Powered by Gemini 2.5-flash to generate custom industry case sizing prompts and pinpoint exact calculation weak spots.
• Multi-Device Cloud Sync: Secure optional tenant-scoped authentication and Cloud Firestore synchronization across devices.
• Generous Free Tier & Pro Upgrade: 100% offline-capable free tier with zero ads, plus Pro unlocks for advanced analytics, unlimited Fermi workbooks, PDF readiness reports, and Anki export packs.

Privacy Policy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
    "changelogs/10000.txt": "Initial release of QuantSprint: ultra-fast mental math sprints, Fermi market sizing trees, and Gemini AI coaching."
}

translations = {
    "es-ES": {
        "title": "QuantSprint: Cálculo Mental",
        "short_desc": "Cálculo mental ultrarrápido, delta % y terminal de dimensionamiento Fermi.",
        "full_desc": """QuantSprint es el estudio definitivo de cálculo mental sin retraso, delta porcentual y dimensionamiento de mercado para casos de entrevista, diseñado para consultores, banqueros de inversión y profesionales de alto rendimiento.

Domina la aritmética de alta frecuencia a través de nuestra interfaz de terminal financiera suiza, con un teclado numérico táctil personalizado de latencia cero, gráficos de respuesta en tiempo real y análisis de cuellos de botella.

CARACTERÍSTICAS PRINCIPALES:
• Arena de cálculo mental sin retraso: Prácticas aritméticas estilo Zetamac, cambios porcentuales, tasas CAGR y conversiones de fracción a decimal con precisión milisegunda.
• Teclado táctil personalizado: Diseñado para entradas rápidas con respuesta háptica y envío automático en coincidencia exacta.
• Árbol de tallaje Fermi: Cuadernos de estimación de mercado estructurados top-down y bottom-up con validación automática de unidades.
• Entrenador de casos y diagnóstico IA: Impulsado por Gemini 2.5-flash para generar casos personalizados y detectar debilidades de cálculo.
• Sincronización en la nube multiinquilino: Autenticación segura opcional y sincronización en Cloud Firestore entre dispositivos.
• Plan gratuito generoso y Pro: 100% sin conexión, sin anuncios, con opciones Pro para análisis avanzados, árboles Fermi ilimitados y reportes PDF.

Política de Privacidad: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "Lanzamiento inicial de QuantSprint: super sprints de calculo mental, arboles Fermi y coaching de IA Gemini."
    },
    "pt-BR": {
        "title": "QuantSprint: Matematica Mental",
        "short_desc": "Matematica mental ultrarrapida, delta % e terminal de dimensionamento Fermi.",
        "full_desc": """QuantSprint e o estudio definitivo de matematica mental sem atraso, delta percentual e dimensionamento de mercado para entrevistas de caso, projetado para consultores, banqueiros de investimento e profissionais de alto desempenho.

Domine a aritmetica de alta frequencia atraves da nossa interface de terminal financeiro suico, apresentando um teclado numerico tatil personalizado de zero latencia, sparklines de tempo de resposta ao vivo e analises adaptativas de gargalos.

PRINCIPAIS RECURSOS:
• Arena de matematica mental sem atraso: Exercicios aritmeticos estilo Zetamac, mudancas percentuais, taxas CAGR e conversoes de fracao para decimal com precisao submilisegundo.
• Teclado tatil personalizado: Projetado para entrada rapida com feedback tatil e envio automatico em correspondencia exata.
• Arvores de dimensionamento Fermi: Cadernos de estimativa de mercado estruturados top-down e bottom-up com validacao automatica de unidades.
• Treinador de casos IA e diagnosticos de gargalos: Alimentado por Gemini 2.5-flash para gerar prompts de casos personalizados e identificar pontos fracos.
• Sincronizacao em nuvem multi-tenant: Autenticacao opcional segura e sincronizacao no Cloud Firestore entre dispositivos.
• Plano gratuito generoso e Pro: 100% offline, sem anuncios, com recursos Pro para analises avancadas, arvores Fermi ilimitadas e relatorios PDF.

Politica de Privacidade: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "Lancamento inicial do QuantSprint: sprints ultrarrapidos de matematica mental, arvores Fermi e coaching de IA Gemini."
    },
    "fr-FR": {
        "title": "QuantSprint: Calcul Mental",
        "short_desc": "Calcul mental ultra-rapide, delta % et terminal d'estimation de marche Fermi.",
        "full_desc": """QuantSprint est le studio ultime de calcul mental sans latence, de delta en pourcentage et de dimensionnement de marche pour entretiens de cas, concu pour les consultants, banquiers d'affaires et professionnels exigeants.

Maîtrisez l'arithmetique a haute frequence grace a notre interface de terminal financier suisse, dotee d'un pave numerique tactile personnalise a zero latence, de graphiques de temps de reponse en direct et d'analyses de goulets d'etranglement.

CARACTERISTIQUES CLES :
• Arene de calcul mental sans latence : Exercices arithmetiques de style Zetamac, variations en pourcentage, taux CAGR et conversions de fractions avec une precision sub-milliseconde.
• Clavier tactile personnalise : Concu pour une saisie rapide avec retour haptique et validation automatique en cas de correspondance exacte.
• Arbre de dimensionnement Fermi : Classeurs d'estimation de marche structures top-down et bottom-up avec validation automatique des unites.
• Coach de cas IA et diagnostics : Propulse par Gemini 2.5-flash pour generer des cas personnalises et identifier vos faiblesses de calcul.
• Synchronisation cloud multi-locataire : Authentification securisee optionnelle et synchronisation Cloud Firestore entre appareils.
• Offre gratuite genereuse et Pro : 100 % hors ligne sans publicite, avec des options Pro pour analyses avancees, arbres Fermi illimites et rapports PDF.

Politique de Confidentialite : https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "Premiere version de QuantSprint : sprints de calcul mental ultra-rapides, arbres Fermi et coaching Gemini IA."
    },
    "de-DE": {
        "title": "QuantSprint: Kopfrechnen",
        "short_desc": "Blitzschnelles Kopfrechnen, Delta % und Fermi-Marktschaetzungs-Terminal.",
        "full_desc": """QuantSprint ist das ultimative, verzoegerungsfreie Kopfrechen-, Prozentdelta- und Case-Interview-Marktgroessenbestimmungsstudio fuer Berater, Investmentbanker, Quants und leistungsstarke Profis.

Meistern Sie Hochfrequenzarithmetik ueber unsere Schweizer Finanzterminal-Infrastruktur mit einer massgeschneiderten, taktile Null-Latenz-Zehnertastatur, Live-Latenz-Sparklines und adaptiven Engpass-Analysen.

HAUPTMERKMALE:
• Verzoegerungsfreie Kopfrechen-Arena: Zetamac-aehnliche Arithmetik-Drills, Prozentanderueng, CAGR-Wachstumsraten und Bruchteil-Dezimal-Konvertierungen mit Unter-Millisekunden-Praezision.
• Benutzerdefinierte taktile Tastatur: Entwickelt fuer blitzschnelle Eingaben mit haptischem Feedback und automatischem Absenden bei exakter Uebereinstimmung.
• Fermi-Marktmodellierungsbaum: Strukturierte Top-Down- und Bottom-Up-Marktschaetzungs-Workbooks mit automatischer Einheitenvalidierung.
• KI-Fall-Coach und Engpass-Diagnostik: Angetrieben von Gemini 2.5-flash zur Generierung massgeschneiderter Branchenfaelle und zur Lokalisierung von Rechenschwachstellen.
• Mandantenfaehige Cloud-Synchronisation: Sichere optionale authentifizierungsbasierte Cloud Firestore-Synchronisierung ueber Gerate hinweg.
• Grosszuegige kostenlose Stufe und Pro: 100 % offlinefaehig ohne Werbung, plus Pro-Freischaltungen fuer erweiterte Analysen, unbegrenzte Fermi-Baeume und PDF-Berichte.

Datenschutzrichtlinie: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "Erstveroeffentlichung von QuantSprint: ultraschnelle Kopfrechen-Sprints, Fermi-Marktbaeume und Gemini-KI-Coaching."
    },
    "it-IT": {
        "title": "QuantSprint: Calcolo Mentale",
        "short_desc": "Calcolo mentale ultrarapido, delta % e terminale di dimensionamento Fermi.",
        "full_desc": """QuantSprint e lo studio definitivo di calcolo mentale senza ritardi, delta percentuale e dimensionamento di mercato per case interview, progettato per consulenti, investment banker e professionisti di alto livello.

Padroneggia l'aritmetica ad alta frequenza attraverso la nostra interfaccia di terminale finanziario svizzero, caratterizzata da un tastierino numerico tattile personalizzato a latenza zero, grafici di risposta in tempo reale e analisi dei colli di bottiglia.

CARATTERISTICHE PRINCIPALI:
• Arena di calcolo mentale senza ritardi: Esercizi aritmetici stile Zetamac, variazioni percentuali, tassi CAGR e conversioni frazione-decimale con precisione al millisecondo.
• Tastierino tattile personalizzato: Progettato per immissioni rapidissime con feedback aptico e invio automatico su corrispondenza esatta.
• Albero di dimensionamento Fermi: Quaderni di stima del mercato strutturati top-down e bottom-up con convalida automatica delle unità.
• Coach di casi IA e diagnostica dei colli di bottiglia: Alimentato da Gemini 2.5-flash per generare prompt di casi personalizzati e individuare debolezze di calcolo.
• Sincronizzazione cloud multi-tenant: Autenticazione protetta opzionale e sincronizzazione Cloud Firestore tra dispositivi.
• Generoso piano gratuito e Pro: 100% offline senza pubblicità, con sblocco Pro per analisi avanzate, alberi Fermi illimitati e report PDF.

Informativa sulla Privacy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "Rilascio iniziale di QuantSprint: sprint di calcolo mentale ultraveloci, alberi Fermi e coaching IA Gemini."
    },
    "ja-JP": {
        "title": "QuantSprint: 暗算・市場推計",
        "short_desc": "超高速暗算ドリル、%デルタ & フェルミ推定ターミナル。",
        "full_desc": """QuantSprintは、コンサルタント、投資銀行家、クオンツ、トップビジネスパーソンのための究極の遅延ゼロ暗算・ケース面接市場推計スタジオです。

スイス金融ターミナルデザインのカスタム触覚ゼロレイテンシーテンキー、リアルタイム応答速度スパークライン、適応型ボトルネック分析により、高頻度算数をマスターできます。

主な機能：
• 遅延ゼロ暗算アリーナ：Zetamacスタイルの算数ドリル、パーセンテージ変化、CAGR成長率、分数変換をミリ秒単位の精度で訓練。
• カスタム触覚キーパッド：ハプティックフィードバックと完全一致時の自動送信機能を備えた超高速入力設計。
• フェルミ推計ツリー：単位バランス自動検証機能付きの構造化トップダウン・ボトムアップ市場推計ワークブック。
• AIケースコーチ＆ボトルネック診断：Gemini 2.5-flashを搭載し、カスタム業界ケースプロンプトの生成と計算の弱点特定を実現。
• マルチテナントクラウド同期：安全なオプショナル認証とデバイス間でのCloud Firestore同期。
• 充実の無料プランとPro：完全オフライン対応・広告なしの無料版に加え、Proでは高度な分析、無制限のフェルミツリー、PDFレポートを提供。

プライバシーポリシー：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "QuantSprint初リリース：超高速暗算スプリント、フェルミ推計ツリー、Gemini AIコーチング機能。"
    },
    "ko-KR": {
        "title": "QuantSprint: 암산 및 페르미",
        "short_desc": "초고속 암산 드릴, % 델타 및 페르미 시장 규모 추정 터미널.",
        "full_desc": """QuantSprint는 컨설턴트, 투자은행가, 퀀트 및 최고 성과 전문가를 위한 최고의 지연 없는 암산, 퍼센트 델타 및 케이스 인터뷰 시장 규모 추정 스튜디오입니다.

맞춤형 햅틱 제로 레이턴시 숫자 키패드, 실시간 응답 시간 스파크라인, 적응형 병목 현상 분석을 갖춘 스위스 파이낸셜 터미널 인터페이스를 통해 고빈도 산수를 마스터하세요.

주요 기능:
• 지연 없는 암산 아레나: Zetamac 스타일 산수 드릴, 백분율 변화, CAGR 성장률, 분수-소수 변환을 밀리초 단위 정밀도로 연습.
• 맞춤형 햅틱 키패드: 햅틱 피드백 및 정확히 일치 시 자동 제출 기능으로 초고속 입력 지원.
• 페르미 추정 트리: 자동 단위 균형 검증이 포함된 구조화된 탑다운 및 바텀업 시장 추정 워크북.
• AI 케이스 코치 및 병목 진단: Gemini 2.5-flash 탑재로 맞춤형 산업 케이스 프롬프트 생성 및 계산 약점 정밀 진단.
• 멀티 테넌트 클라우드 동기화: 안전한 선택적 인증 및 기기 간 Cloud Firestore 동기화.
• 관대한 무료 플랜 및 Pro: 광고 없는 100% 오프라인 지원 무료 플랜과 고급 분석, 무제한 페르미 트리, PDF 보고서를 제공하는 Pro 업그레이드.

개인정보 처리방침: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "QuantSprint 최초 출시: 초고속 암산 스프린트, 페르미 시장 추정 트리, Gemini AI 코칭."
    },
    "zh-CN": {
        "title": "QuantSprint: 心算与费米估算",
        "short_desc": "零延迟心算冲刺、%增长率计算与费米市场估算终端。",
        "full_desc": """QuantSprint 是专为咨询顾问、投行精英、量化分析师及高阶求职者打造的终极零延迟心算、百分比变化与case面试市场估算工作室。

通过瑞士金融终端风格的界面掌握高频算术，内置自定义零延迟触觉数字键盘、实时响应延迟曲线及自适应瓶颈分析。

核心功能：
• 零延迟心算竞技场：Zetamac 风格算术训练、百分比变化、CAGR 复合增长率及分数转小数，毫秒级精度。
• 自定义触觉键盘：专为极速输入设计，支持触觉振动反馈及完全匹配时自动提交。
• 费米市场估算树：结构化自上而下与自下而上市场估算工作簿，内置单位平衡自动校验。
• AI 案例教练与瓶颈诊断：搭载 Gemini 2.5-flash，生成定制行业案例提问并精准定位计算弱点。
• 多租户云端同步：安全可选的租户认证及设备间 Cloud Firestore 数据同步。
• 丰厚免费版与 Pro 升级：100% 离线可用且零广告，Pro 解锁高级分析、无限费米树、PDF 面试准备报告及 Anki 记忆卡包。

隐私政策：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "QuantSprint 首次发布：超高速心算冲刺、费米市场估算树与 Gemini AI 智能教练。"
    },
    "hi-IN": {
        "title": "QuantSprint: मानसिक गणित",
        "short_desc": "बिजली की तेजी से मानसिक गणित, % डेल्टा और फर्मि मार्केट साइजिंग टर्मिनल।",
        "full_desc": """QuantSprint सलाहकारों, निवेश बैंकरों और उच्च-achieving पेशेवरों के लिए डिज़ाइन किया गया अंतिम शून्य-विलंब मानसिक गणित, प्रतिशत डेल्टा और केस-इंटरव्यू मार्केट-साइजिंग स्टूडियो है।

हमारे स्विस फाइनेंशियल टर्मिनल इंटरफ़ेस के माध्यम से उच्च-आवृत्ति अंकगणित में महारत हासिल करें, जिसमें कस्टम टैक्टाइल शून्य-विलंब संख्यात्मक कीपैड, लाइव प्रतिक्रिया समय स्पार्कलाइन और अनुकूलनीय बॉटनेक एनालिटिक्स शामिल हैं।

मुख्य विशेषताएं:
• शून्य-विलंब मानसिक गणित एरिना: Zetamac-शैली के अंकगणित अभ्यास, प्रतिशत परिवर्तन, CAGR विकास दर और अंश-से-दशमलव रूपांतरण।
• कस्टम टैक्टाइल कीपैड: हैप्टिक फीडबैक और सटीक मिलान पर ऑटो-सबमिट के साथ तेज गति से इनपुट के लिए डिज़ाइन किया गया।
• फर्मि मार्केट-साइजिंग ट्री: स्वचालित यूनिट-बैलेंसिंग सत्यापन के साथ संरचित टॉप-डाउन और बॉटम-अप मार्केट अनुमान वर्कबुक।
• AI केस कोच और बॉटनेक डायग्नोस्टिक: कस्टम उद्योग केस संकेत उत्पन्न करने और गणना की कमजोरियों को इंगित करने के लिए Gemini 2.5-flash द्वारा संचालित।
• बहु-किरायेदार क्लाउड सिंक: उपकरणों के बीच सुरक्षित वैकल्पिक प्रमाणीकरण और Cloud Firestore सिंक।
• उदार मुफ्त टियर और प्रो अपग्रेड: विज्ञापनों के बिना 100% ऑफ़लाइन-सक्षम मुफ्त टियर, साथ ही उन्नत विश्लेषण और असीमित फर्मि पेड़ों के लिए प्रो अनलॉक।

गोपनीयता नीति: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "QuantSprint का प्रारंभिक रिलीज़: अति-तेज मानसिक गणित स्प्रिंट, फर्मि मार्केट साइजिंग ट्री और जेमिनी AI कोचिंग।"
    },
    "id": {
        "title": "QuantSprint: Matematika Mental",
        "short_desc": "Matematika mental kilat, delta % & terminal case sizing market Fermi.",
        "full_desc": """QuantSprint adalah studio matematika mental tanpa jeda, delta persentase, dan market-sizing wawancara kasus terbaik yang dirancang untuk konsultan, investment banker, dan profesional berprestasi tinggi.

Kuasai aritmetika frekuensi tinggi melalui antarmuka Swiss Financial Terminal kami, menampilkan keypad numerik taktil kustom tanpa latensi, sparkline waktu respons langsung, dan analisis hambatan adaptif.

FITUR UTAMA:
• Arena Matematika Mental Tanpa Jeda: Latihan aritmetika gaya Zetamac, perubahan persentase, tingkat pertumbuhan CAGR, dan konversi pecahan ke desimal dengan presisi sub-milidetik.
• Keypad Taktil Kustom: Direkayasa untuk entri cepat kilat dengan umpan balik haptik dan pengiriman otomatis pada kecocokan persis.
• Pohon Market-Sizing Fermi: Buku kerja estimasi pasar terstruktur top-down dan bottom-up dengan validasi penyeimbangan satuan otomatis.
• Pelatih Case AI & Diagnostik Hambatan: Didukung oleh Gemini 2.5-flash untuk menghasilkan prompt case industri kustom dan menentukan titik lemah perhitungan.
• Sinkronisasi Cloud Multi-Tenant: Autentikasi aman opsional dan sinkronisasi Cloud Firestore lintas perangkat.
• Paket Gratis Murah Hati & Pro: 100% dapat digunakan offline tanpa iklan, ditambah upgrade Pro untuk analitik tingkat lanjut, pohon Fermi tak terbatas, dan laporan PDF.

Kebijakan Privasi: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "Rilis perdana QuantSprint: sprint matematika mental kilat, pohon market sizing Fermi, dan coaching AI Gemini."
    },
    "tr-TR": {
        "title": "QuantSprint: Zihinsel Matematik",
        "short_desc": "Simsek hiziyla zihinsel matematik, % delta ve Fermi pazar boyutlandirma.",
        "full_desc": """QuantSprint; danismanlar, yatirim bankacilari ve ust duzey profesyoneller icin tasarlanmis gecikmesiz nihai zihinsel matematik, yuzde delta ve vaka mulakati pazar boyutlandirma studyosudur.

Ozel dokunsal sifir gecikmeli sayisal tus takimi, canli yanit suresi grafikleri ve uyarlanabilir darbogaz analizleri iceren Isvicre Finansal Terminal arayuzumuzle yuksek frekansli aritmetikte ustalasin.

TEMEL OZELLIKLER:
• Gecikmesiz Zihinsel Matematik Arenasi: Zetamac tarzi aritmetik alistirmalari, yuzde degisimleri, CAGR buyume oranlari ve kesir donusumleri.
• Ozel Dokunsal Tus Takimi: Haptik geri bildirim ve tam eslesmede otomatik gonderme ile hizli veri girisi icin tasarlandi.
• Fermi Pazar Boyutlandirma Agaci: Otomatik birim dogrulama ozellikli yapilandirilmis yukaridan asagiya ve asagidan yukariya pazar tahmin calisma kitaplari.
• Yapay Zeka Vaka Koco ve Darbogaz Teşhisi: Ozel endustri vaka komutlari uretmek ve hesaplama zayifliklarini belirlemek icin Gemini 2.5-flash ile guclendirildi.
• Cok Kiracili Bulut Senkronizasyonu: Cihazlar arasi guvenli istege bagli kimlik dogrulama ve Cloud Firestore senkronizasyonu.
• Comert Ucretsiz Surum ve Pro: Reklamsiz %100 cevrimdisi calisabilen ucretsiz surum ve gelismis analitik ile sinirsiz Fermi agaclari sunan Pro yukseltmesi.

Gizlilik Politikasi: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "QuantSprint'in ilk surumu: ultra hizli zihinsel matematik sprintleri, Fermi pazar agaclari ve Gemini AI kocpugu."
    },
    "ar": {
        "title": "QuantSprint: حساب ذهني وقرارات",
        "short_desc": "حساب ذهني فائق السرعة، نسبة التغير وتقدير السوق فيرمي.",
        "full_desc": """QuantSprint هو الاستوديو النهائي للحساب الذهني بدون تأخير، ونسبة التغير، وتقدير حجم السوق لمقابلات الحالة، مصمم خصيصاً للمستشارين والمصرفيين الاستثماريين والمحترفين المتميزين.

أتقن العمليات الحسابية عالية التردد من خلال واجهة المحطة المالية السويسري، والتي تتميز لوحة مفاتيح رقمية مخصصة بلا تأخير مع استجابة باللمس، ورسوم بيانية مباشرة للسرعة وتحليلات العقبات.

الميزات الرئيسية:
• ساحة حساب ذهني بدون تأخير: تدريبات حسابية على غرار Zetamac، وتغيرات النسبة المئوية، ومعدلات النمو CAGR، وتحويلات الكسور بدقة فائقة.
• لوحة مفاتيح لمسية مخصصة: مصممة للإدخال السريع مع استجابة الاهتزاز والإرسال التلقائي عند التطابق التام.
• شجرة تقدير فيرمي: دفاتر عمل مهيكلة لتقدير السوق من الأعلى لأسفل ومن الأسفل لأعلى مع التحقق التلقائي من الوحدات.
• مدرب الحالات بالذكاء الاصطناعي وتشخيص العقبات: مدعوم بواسطة Gemini 2.5-flash لتوليد حالات مخصصة وتحديد نقاط الضعف بدقة.
• مزامنة سحابية متعددة المستأجرين: مصادقة آمنة اختيارية ومزامنة Cloud Firestore عبر الأجهزة.
• إصدار مجاني سخي وترقية Pro: يعمل بدون إنترنت بنسبة 100% وبدون إعلانات، مع ميزات Pro المتقدمة لتحليلات الشاملة وأشجار فيرمي غير المحدودة.

سياسة الخصوصية: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint""",
        "changelog": "الإصدار الأول من QuantSprint: سباقات حساب ذهني فائقة السرعة، أشجار تقدير فيرمي، ومدرب ذكاء اصطناعي Gemini."
    }
}

os.makedirs(base_dir, exist_ok=True)

for locale in locales:
    loc_dir = os.path.join(base_dir, locale)
    os.makedirs(loc_dir, exist_ok=True)
    changelog_dir = os.path.join(loc_dir, "changelogs")
    os.makedirs(changelog_dir, exist_ok=True)

    if locale == "en-US":
        t = metadata_en["title.txt"]
        s = metadata_en["short_description.txt"]
        f = metadata_en["full_description.txt"]
        c = metadata_en["changelogs/10000.txt"]
    else:
        data = translations[locale]
        t = data["title"]
        s = data["short_desc"]
        f = data["full_desc"]
        c = data["changelog"]

    if len(t) > 30:
        print(f"ERROR: {locale} title exceeds 30 chars: '{t}' ({len(t)})")
    if len(s) > 80:
        print(f"ERROR: {locale} short_description exceeds 80 chars: '{s}' ({len(s)})")

    with open(os.path.join(loc_dir, "title.txt"), "w", encoding="utf-8") as file:
        file.write(t)
    with open(os.path.join(loc_dir, "short_description.txt"), "w", encoding="utf-8") as file:
        file.write(s)
    with open(os.path.join(loc_dir, "full_description.txt"), "w", encoding="utf-8") as file:
        file.write(f)
    with open(os.path.join(changelog_dir, "10000.txt"), "w", encoding="utf-8") as file:
        file.write(c)

print("SUCCESS: All 13 locales metadata generated and validated.")
