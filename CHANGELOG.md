# Changelog

## 1.3.0-beta.10 — 2026-12-01

- تحسين النظام البصري لجميع الصفحات وفق مبادئ Google Design for Driving مع دعم متكامل للوضعين الداكن والفاتح.
- توحيد الهوامش والأشكال والخطوط والمحاذاة وتكبير أهداف اللمس الرئيسية لشاشة السيارة الأفقية.
- حذف سطر مصدر السرعة من الشاشة الرئيسية وتحسين مواضع قراءات الإطارات وتباين حالة الطقس غير المتاحة.
- إظهار حالة Wi-Fi وBluetooth الفعلية في شريط الحالة مع تمييز الاتصال والتعطيل.
- تحسين صفحة `4×4` والبوصلة أثناء توقف السيارة، وتحسين توافق السرعة المعروضة مع قراءة GWM الأصلية.
- تلوين ضغط الإطارات بالبرتقالي عند `25 PSI` أو أقل وبالأحمر عند `15 PSI` أو أقل.
- تبسيط صفحة التطبيقات لتعرض التطبيقات القابلة للفتح فقط بأيقوناتها وأسمائها، مع فتح التطبيق عند لمس العنصر.
- تحسين صفحات المواعيد والراديو والإعدادات وشريط التنقل مع المحافظة على وظائف التطبيق ومصادر بيانات المركبة.

## 1.3.0-beta.9 — 2026-11-30

- تبسيط شريط التنقل إلى ستة أقسام متساوية: الرئيسية، المواعيد، الراديو، 4×4، التطبيقات، والإعدادات.
- حذف أقسام الخرائط والوسائط والمركبة، وتغيير اسم الطرق الوعرة إلى `4×4`.
- عرض جميع التطبيقات المثبتة، بما فيها تطبيقات وخدمات النظام، مع البحث والتصفية والتحديث التلقائي.
- تكبير نصوص وأيقونات شريط التنقل وتحسين وضوحها على شاشة 1920×1080.
- إضافة خيار ملء الشاشة واختباره مع أشرطة نظام شاشة السيارة.
- اعتماد سرعة GWM الخام دون معايرة، مع إبقاء المعايرة للمصادر الاحتياطية فقط.
- إضافة فحص بوصلة GWM وتحريك سهم البوصلة في الرئيسية وصفحة 4×4 حتى عند توفر اتجاه السيارة أثناء التوقف.
- إضافة الطقس حسب الموقع وملخص مهمتين مستحقتين في الشاشة الرئيسية.


## 1.3.0-beta.8 — 2026-11-29

- إضافة صفحة مواعيد الصيانة والتأمين والإطارات والبطارية مع تذكير حسب التاريخ أو العداد.
- تحسين الشاشة الرئيسية: ساعة وتاريخ وصلاة، وقود ومدى، RPM بالآلاف، ومسافة كلية بدل عزم المحرك.
- تحسين مواضع قراءات الإطارات وقبول القيم المتاحة من منصة GWM دون إسقاط القراءات غير المعتادة.
- إضافة اختيار نمط الساعة 12/24 ساعة وتشغيل التطبيق مع شاشة السيارة.
- إضافة معايرة رقم السرعة المعروض من `-5` إلى `+5 كم/س` دون تغيير قراءة السيارة الأصلية.
- حفظ جميع الخيارات محليًا واستعادتها بعد إعادة تشغيل التطبيق.

## 1.3.0-beta.7 — 2026-11-29

- إعادة تصميم الواجهة بأسلوب Premium Automotive HMI مع مشهد مركزي مفتوح لسيارة Haval H9.
- إضافة نظام تصميم موحد للوضعين الداكن والفاتح وخط IBM Plex Sans Arabic.
- عرض قراءات ضغط وحرارة الإطارات بصورة عائمة حول السيارة دون بطاقات ثقيلة.
- تحسين شريط التنقل والصفحات التفصيلية والطرق الوعرة والإعدادات لشاشة 1920×1080.
- توحيد جميع الأرقام والتواريخ والمدد على الأرقام الإنجليزية `0–9` مع بقاء الواجهة العربية RTL.
- الحفاظ على منطق بيانات السيارة والصلاحيات والتحديث والتحكم الآمن بالأبواب دون تغيير.

## 1.3.0-beta.6 — 2026-11-28

- أضيف التاريخ الهجري بتقويم أم القرى والتاريخ الميلادي داخل بطاقة السرعة.
- أضيف موعد الصلاة القادمة والعد التنازلي اعتمادًا على موقع السيارة.
- بعد الأذان يظهر الوقت المنقضي لمدة 30 دقيقة، ثم ينتقل تلقائيًا للصلاة التالية.
- أضيف التعامل مع فجر اليوم التالي وزيادة وقت العشاء في رمضان وفق إعداد أم القرى.
- يحتفظ التطبيق بآخر موقع GPS صالح عند انقطاع الإشارة مؤقتًا.
- أُصلحت ساعة التطبيق لتتحدث باستمرار بدل ثباتها عند وقت التشغيل.

## 1.3.0-beta.5 — 2026-11-28

- Added capability-gated lock and unlock controls to the landscape home screen.
- Use only Android Automotive's official `DOOR_LOCK` property and OEM-granted `CONTROL_CAR_DOORS` permission.
- Require fresh speed and gear readings, a fully stopped vehicle, Park, and explicit confirmation before every command.
- Verify the resulting lock state and never retry a vehicle write automatically.
- Keep the legacy GWM Binder integration read-only; unavailable OEM authorization leaves the buttons safely disabled with a clear reason.
- Improved Android Automotive 9 connection readiness checks and added door-control capability to the privacy-limited diagnostic report.

## 1.3.0-beta.4 — 2026-11-27

- Expanded the GWM provider with tyre pressure and temperature, trip, fuel consumption, transmission temperature, steering angle, wheel speeds, torque, doors, drive mode and differential state.
- Added a live read-only Binder listener with a safe periodic snapshot fallback for the detected H9 SA8155 platform.
- Fixed Android Car API initialization on Android Automotive 9.
- Added per-signal availability to the privacy-limited compatibility report.
- Added GitHub update checks, an update icon, verified APK download, SHA-256 validation and signer validation before installation.

## 1.3.0-beta.3 — 2026-11-27

- Added a read-only Android Automotive property bridge for H9 2025 head units.
- Added a read-only fallback for the older GWM adapter service.
- Added BeanTechs, Car Service, TBOX, SOME/IP and cluster package diagnostics.
- Rebuilt the settings screen so compatibility details remain visible on 720px car displays.
- Added a privacy-limited copyable compatibility report and ADB collection tool.
- Fixed the header so it only says connected after receiving live vehicle data.
- Expire stale vehicle readings instead of leaving old values on screen.

## 1.3.0-beta.2 — 2026-11-26

- Redesigned the app for wide in-car landscape displays.
- Added a fixed side navigation rail and three-pane driving layout.
- Added redesigned driving, off-road, vehicle, apps and settings screens.
- Improved Arabic RTL layout, large touch targets and glanceable vehicle metrics.
- Kept GPS, demo data, diagnostics, native maps and media integrations.

## 1.3.0-beta.1 — 2026-11-24

- Initial Android 9+ project and reproducible Gradle build.
- Arabic/English landscape dashboard with light and dark themes.
- Demo, GPS, GWM probe, Android Automotive probe and OBD provider architecture.
- Vehicle, off-road, apps, settings and diagnostics screens.
- Room and DataStore persistence foundations.
- Unit tests for reading availability and staleness.
