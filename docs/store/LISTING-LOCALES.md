# Localised Play Store listings

The English listing is in [`LISTING.md`](LISTING.md). This file holds the other store
languages, so the app is findable by Muslims searching in their own language rather than in
English.

> **From 1.7.0 the store listing is in SIX languages only, the same six as the app** (Ali, 12 Nov 2026): English, Arabic,
> Urdu, Bengali, Turkish and Indonesian. The three store only translations that 1.5.0 and 1.6.0 carried have no 1.7.0 text,
> and **on the 1.7.0 release day they are deleted in the Play Console** (Store listings, Manage translations; Ali presses).
> Their older blocks further down are history, not text to paste. No new listing language until the app itself has it.

**No code change is involved.** A localised store listing is purely a Play Console entry:
Play Console → *Grow* → *Store presence* → *Store listings* → **Add translations**. Each
language gets its own title, short description and full description. Screenshots and the
feature graphic are reused automatically unless you upload language-specific ones.

> **The app is in English, Urdu, Turkish and Indonesian since 1.3.1, Arabic since 1.5.0 and Bengali from 1.6.0.**
> The three other listings below (Malay, French, Hindi) are store text only, for discoverability: a user in
> Kuala Lumpur will find SajdaTime in Malay and then open an app in English, or in one of its other five languages.
> That is a normal and accepted trade-off, since the numbers, the prayer names and the compass are
> understood regardless.

> **Corrected 9 Oct 2026 (drafts only, none of these is in Play).** The privacy bullets and short descriptions used to say "no analytics, no tracking, no crash reporting". That stopped being true when optional usage counts shipped in 1.3.0, so each language now follows the English listing: optional usage counts the user controls in Settings, no crash reporting, coordinates never part of the counts. The calculation method line used to say it was chosen for "your region"; it is chosen from the Sunni or Shia setting (Muslim World League or Jafari), so it now says that. The "app stays in English" note is also corrected: 1.3.1 ships Urdu, Turkish and Indonesian in the app.

> **Rewritten 16 Oct 2026 (security and visibility pass; drafts only, none of these is in Play).** Each language now has a title,
> a short description and a full description chosen against what people in that market search for (evidence and the search phrases
> per language are in `docs/HANDOVER.md` 5.22), with all of 1.4.0's features, the full disclaimer (all four points the English one makes,
> `docs/HANDOVER.md` §5.15), the dua request, and the privacy claims corrected to the true one: the times are worked out on the phone,
> the developer never receives the location, and the town name is looked up through Android, which on most phones asks Google
> (`docs/HANDOVER.md` 5.21). Price and promotion words ("no ads", "free" and their translations) are out of every title and short
> description because the Console flags them on the English listing and checks each language separately. They stay in the full
> descriptions, where they are content. **The January swap line in each section is the Ramadan bullet for early January:** if you publish
> before then, use the release text as it stands. French drops the high latitude bullet for room. All lengths are measured by script,
> newlines counted, and checked again at paste time.
>
> **Translation status.** Written by Claude with no native speaker review, by the owner's decision of
> 9 Oct 2026. Correct any mistake a user reports. Do not tell users a translation awaits review.

---

## 1.8.0 listings, 26 Nov 2026 (paste on release day; not live)

Translated from the 1.8.0 English in [LISTING.md](LISTING.md): the 1.7.0 full descriptions below with the same edits, Ali's
"Tighten wording" choice of 26 Nov 2026. Edits: the Timetable bullet gains the picture (and loses "in one tap"); a new bullet "Optional reminders: morning and evening adhkar, Surah Al-Kahf on Fridays" under Alerts and adhan; the 13 methods line names six well known methods instead of all thirteen (the count stays); the Free paragraph drops "no subscription". To fit their limits, Turkish names five methods (no Karachi), Indonesian names Kemenag/MUIS in place of ISNA and Karachi and also writes "1 atau 2 hari" and "salin papan masjid". Store picture 06 (Timetable) still shows the 1.7.0 header without Share picture: left on purpose, the brief keeps the rest of the listing untouched. What's new describes the picture rather than asking anyone to share it (review, 26 Nov 2026). Terms as in the app's strings (adhkar, Surah Al-Kahf in each language's
own form). Checked by Claude, no native review (owner's rule). Counts by script, spaces and line breaks included.

| Language | Full description | What's new |
|---|---:|---:|
| Arabic (ar) | 3621 / 4000 | 209 / 500 |
| Urdu (ur) | 3961 / 4000 | 222 / 500 |
| Turkish (tr-TR) | 3994 / 4000 | 279 / 500 |
| Indonesian (id-ID) | 3997 / 4000 | 249 / 500 |
| Bengali (bn-BD) | 3990 / 4000 | 208 / 500 |

### Arabic (ar), 1.8.0

**What's new** `209 / 500`

```
جديد: تذكير اختياري بأذكار الصباح والمساء بعد الفجر وبعد العصر، والنقر عليه يفتح التسبيح. وتذكير اختياري يوم الجمعة قبل صلاة الجمعة أو الظهر بساعة، مع سورة الكهف. ومواقيت اليوم صورةً للمشاركة من جدول المواقيت.
```

**Full description** `3621 / 4000`

```
يمنحك SajdaTime مواقيت الصلاة وتنبيهات الأذان وبوصلة تحدد اتجاه القبلة ومتتبّعًا خاصًا للصلاة، للمسلمين من السنة والشيعة، على هاتفك وساعة Wear OS.
بالإنجليزية والعربية والأردية والبنغالية والتركية والإندونيسية. تُحسب المواقيت على هاتفك نفسه، لا حاجة إلى تغطية. بلا إعلانات، وبلا حساب.

مواقيت الصلاة والقبلة

• الفجر والشروق والظهر والعصر والمغرب والعشاء، والوقت المتبقي وسماء متغيّرة
• وقت الضحى اختياري (للسنة)
• التاريخ الهجري (التقويم الإسلامي) وتواريخ السنة الإسلامية، بما فيها تواريخ الشيعة، قابلة للتقديم أو التأخير يومًا أو يومين
• اتجاه القبلة: بوصلة إلى الشمال الحقيقي تخبرك إلى أي جهة تستدير، وتهتز حين تتجه نحو الكعبة
• منتصف الليل الإسلامي، والثلث الأخير من الليل، والطريقة التي حُسبت بها مواقيتك
• جدول المواقيت لليوم والأيام الستة التالية، والشهر أو رمضان بصيغة PDF، ومواقيت اليوم صورةً للمشاركة

التنبيهات والأذان

• لكل صلاة: إيقاف، أو إشعار، أو منبّه عالٍ بما يكفي لصلاة الفجر، حتى والتطبيق مغلق.
• أذان للسنة وللشيعة، أو أي صوت على هاتفك، واستمع إليه قبل أن تختار
• تذكير هادئ قبل الصلاة بـ 5 إلى 30 دقيقة، وإشعار صامت بالصلاة التالية
• جرس على كل صلاة لتشغيل تنبيهها أو إيقافه
• فحص التنبيهات: ما الذي يحجبه هاتفك
• تذكير اختياري بأذكار الصباح والمساء، وبسورة الكهف يوم الجمعة

صلواتي

• خاص بك: علّم كل صلاة، وشاهد أسبوعك في حلقات وآخر 30 يومًا في تقويم
• يسجّل ولا يحكم أبدًا. عدّ اختياري للأيام المتتالية، و«إيقاف مؤقت»، ونقله إلى هاتف جديد
• أيام صيام للقضاء: عدد واحد، ينقص واحدًا كلما عوّضت يومًا
• عدّاد تسبيح: 33 أو 99 أو 100 أو بلا هدف

رمضان والعيد

• وقتا السحور والإفطار، وعدّ تنازلي، ومدة الصيام، وإمساكية رمضان، وتهنئة في عيد الفطر وعيد الأضحى
• تذكير بالسحور قبل انتهاء وقته بـ 15 إلى 60 دقيقة، مفعّل تلقائيًا في رمضان
• تذكيرات اختيارية مساء اليوم السابق لصيام التطوع: الاثنين والخميس والأيام البيض وعاشوراء وعرفة وشوال

التطبيقات المصغّرة وساعة Wear OS

• ثلاثة تطبيقات مصغّرة: الصلاة التالية، ومواقيت اليوم، وخمس صلوات في سطر
• تطبيق Wear OS مع بطاقة وبوصلة قبلة، يتبع هاتفك أو يعمل وحده

للجميع

• مظهر فاتح وآخر داكن. ويعمل مع الخط الكبير وقارئات الشاشة

مذهبك ومسجدك

• السنة: الحنفي والشافعي والمالكي والحنبلي، مع قاعدة العصر لكل منها
• الشيعة: الجعفري / الاثنا عشري، بما في ذلك قاعدة المغرب الصحيحة
• 13 طريقة حساب، منها رابطة العالم الإسلامي، ISNA، أم القرى، كراتشي، ديانت (تركيا) والجعفري
• أوقات الجماعة (الإقامة) وصلاة الجمعة في مسجدك
• «طابِق أوقات الدخول مع مسجدك»: راجع كل وقت، وقدّمه أو أخّره حتى 30 دقيقة أو انقل وقت لوحة مسجدك

خصوصيتك

• لا شيء تشتريه، ولا حسابات، ولا تسجيل دخول
• إحصاءات استخدام اختيارية، متوقفة ما لم توافق. ولا تقارير أعطال
• موقع تقريبي يُقرأ والتطبيق مفتوح، أو اكتب اسم بلدتك بدلًا منه. ولا تصل إحداثياتك أبدًا إلى المطوّر ولا إلى إحصاءات الاستخدام
• يأتي اسم بلدتك من خدمة الأماكن في هاتفك، وهي Google في الغالب. والبلدة التي تكتبها يُبحث عنها عبر الإنترنت هناك، أو عبر Open-Meteo

بصراحة: ما هو هذا التطبيق

تطبيق SajdaTime مساعد، وليس مرجعًا دينيًا. يحسب هاتفك هذه الأوقات من موقع الشمس باستخدام طرق حساب منشورة، ولا يقدّمها أي مسجد أو عالم أو جهة. التطبيق من عمل شخص واحد، بمساعدة الذكاء الاصطناعي، وقد يقع فيه الخطأ. وحيث يختلف SajdaTime ومسجدك، فاتبع مسجدك. وإن بدا لك يومًا وقت أو اتجاه غير صحيح، أو لم تكن متأكدًا، فالرجاء أن تسألهم أو تسأل شخصًا آخر مؤهلًا لينصحك.

تُحسب مواقيت الصلاة بمكتبة adhan-java من Batoul Apps، وهي مكتبة مفتوحة المصدر واسعة الاستخدام، وتُقارَن المواقيت بجداول مرجعية مستقلة قبل كل إصدار. ومع ذلك يُقدَّم التطبيق مجانًا وكما هو، دون أي ضمان ودون أي وعد بالدقة، فحيث تهمّك الدقة التامة، فالرجاء ألا تعتمد عليه وحده.

مجاني، وسيبقى مجانيًا

لا نسخة مدفوعة، ولا شيء مقفل. يُقدَّم SajdaTime مجانًا صدقةً جاريةً للأمة.

لا أطلب في المقابل إلا شيئًا واحدًا: أرجو أن تذكرني وعائلتي ووالديّ في دعائك. جزاكم الله خيرًا.
```

### Urdu (ur), 1.8.0

**What's new** `222 / 500`

```
نیا: فجر اور عصر کے بعد صبح و شام کے اذکار کی اختیاری یاددہانی، ٹیپ کرنے پر تسبیح کھلتی ہے۔ جمعہ کی اختیاری یاددہانی، جمعہ یا ظہر سے ایک گھنٹہ پہلے، سورۃ الکہف کے ساتھ۔ آج کے اوقات کی تصویر، اوقات نامہ سے شیئر کرنے کے لیے۔
```

**Full description** `3961 / 4000`

```
آپ کے فون اور Wear OS گھڑی پر SajdaTime سنی اور شیعہ مسلمانوں کو نماز کے اوقات، اذان کے الرٹ، قبلہ نما اور نجی نماز ٹریکر دیتی ہے۔
انگریزی، عربی، اردو، بنگالی، ترکی اور انڈونیشی میں۔ اوقات آپ کے فون پر ہی نکالے جاتے ہیں، سگنل کی ضرورت نہیں۔ نہ اشتہارات، نہ اکاؤنٹ۔

نماز کے اوقات اور قبلہ

• فجر، طلوع آفتاب، ظہر، عصر، مغرب اور عشاء، باقی وقت اور بدلتا آسمان
• چاشت کا اختیاری وقت (سنی)
• ہجری تاریخ (اسلامی کیلنڈر) اور سال کی اسلامی تاریخیں، شیعہ تاریخوں سمیت۔ ایک دو دن آگے پیچھے کر سکتے ہیں
• قبلہ رخ: اصل شمال کے مطابق قبلہ نما، جو مڑنے کی سمت بتائے اور کعبہ کی طرف رخ ہوتے ہی وائبریٹ کرے
• اسلامی آدھی رات، رات کی آخری تہائی، اور آپ کے اوقات کس طریقے سے نکلے
• آج اور اگلے چھ دن کا اوقات نامہ، پورے مہینے یا رمضان کا PDF، اور شیئر کرنے کے لیے آج کے اوقات کی تصویر

الرٹ اور اذان

• ہر نماز کے لیے: بند، اطلاع، یا فجر کے لیے کافی تیز الارم، ایپ بند ہو تب بھی۔
• سنی اور شیعہ کے لیے اذان، یا آپ کے فون کی کوئی بھی آواز، چننے سے پہلے سن لیں
• نماز سے 5 سے 30 منٹ پہلے دھیمی یاددہانی، اور اگلی نماز کی خاموش اطلاع
• ہر نماز پر گھنٹی، جس سے اس کا الرٹ آن یا بند ہو
• الرٹ کی جانچ: فون کیا روک رہا ہے
• صبح و شام کے اذکار اور جمعہ کو سورۃ الکہف کی اختیاری یاددہانی

میری نمازیں

• نجی: ہر نماز پر نشان لگائیں، اپنا ہفتہ دائروں میں اور 30 دن کیلنڈر میں دیکھیں
• یہ صرف ریکارڈ رکھتا ہے، کبھی فیصلہ نہیں کرتا۔ اختیاری لگاتار دن، روکیں، اور نئے فون پر منتقلی
• قضا روزے: ایک ہی گنتی، ہر روزہ رکھنے پر ایک کم
• تسبیح کاؤنٹر: 33، 99، 100 یا کوئی ہدف نہیں

رمضان اور عید

• سحری اور افطار کے اوقات، الٹی گنتی، روزے کا دورانیہ، رمضان کا اوقات نامہ، اور عید الفطر اور عید الاضحیٰ پر مبارکباد
• سحری ختم ہونے سے 15 سے 60 منٹ پہلے سحری کی یاددہانی، رمضان میں خود بخود آن
• سنت روزے سے ایک شام پہلے اختیاری یاددہانی: پیر، جمعرات، ایامِ بیض، عاشورہ، عرفہ، شوال

ویجٹ اور Wear OS

• تین ویجٹ: اگلی نماز، آج کے اوقات اور ایک قطار میں پانچ نمازیں
• Wear OS ایپ، ٹائل اور قبلہ جو فون کے ساتھ یا بغیر چلتی ہیں

سب کے لیے

• روشن اور گہرا تھیم۔ بڑے حروف اور اسکرین ریڈر کے ساتھ کام کرتی ہے

آپ کا مسلک، آپ کی مسجد

• سنی: حنفی، شافعی، مالکی اور حنبلی، ہر ایک کے لیے عصر کا اصول
• شیعہ: جعفری / اثنا عشری، مغرب کے درست اصول سمیت
• حساب کے 13 طریقے، جن میں مسلم ورلڈ لیگ، ISNA، ام القریٰ، کراچی، دیانت اور جعفری شامل ہیں
• آپ کی مسجد کے جماعت (اقامت) اور جمعہ کے اوقات
• «شروع کے اوقات اپنی مسجد سے ملائیں»: ہر نماز کا وقت دیکھیں، اسے 30 منٹ تک آگے پیچھے کریں یا مسجد کے بورڈ سے وقت لیں

آپ کی پرائیویسی

• نہ خریدنے کو کچھ، نہ اکاؤنٹ، نہ سائن اِن
• استعمال کے اختیاری اعداد و شمار، جو آپ کے ہاں کہے بغیر بند رہتے ہیں۔ کوئی کریش رپورٹنگ نہیں
• اندازاً مقام، جو ایپ کھلی ہونے پر ہی دیکھا جاتا ہے، یا اس کی جگہ اپنے شہر کا نام لکھیں۔ آپ کے کوآرڈینیٹس نہ کبھی ڈویلپر کو جاتے ہیں نہ استعمال کے اعداد و شمار میں
• شہر کا نام آپ کے فون کی مقام سروس سے آتا ہے، جو عموماً Google ہوتی ہے۔ آپ کا لکھا ہوا شہر وہیں، یا Open-Meteo کے ذریعے، آن لائن تلاش کیا جاتا ہے

یہ ایپ کیا ہے، سچ سچ

یاد رہے کہ SajdaTime ایک مددگار ہے، کوئی دینی اتھارٹی نہیں۔ آپ کا فون یہ اوقات سورج کی پوزیشن سے، شائع شدہ حسابی طریقوں کے ذریعے نکالتا ہے، اور یہ کسی مسجد، عالم یا اتھارٹی کے فراہم کردہ نہیں۔ یہ ایپ ایک شخص نے مصنوعی ذہانت کی مدد سے بنائی ہے، اور اس میں غلطی ہو سکتی ہے۔ جہاں SajdaTime اور آپ کی مسجد میں اختلاف ہو، وہاں اپنی مسجد کی پیروی کریں۔ اگر کبھی کوئی وقت یا سمت درست نہ لگے، یا آپ کو یقین نہ ہو، تو براہِ کرم اپنی مسجد سے یا کسی اور اہل شخص سے پوچھ لیں جو آپ کی رہنمائی کر سکے۔

نماز کے اوقات Batoul Apps کی adhan-java سے نکالے جاتے ہیں، جو وسیع پیمانے پر استعمال ہونے والی اوپن سورس لائبریری ہے، اور ہر نئے ورژن سے پہلے انہیں آزاد حوالہ جاتی نقشوں سے جانچا جاتا ہے۔ پھر بھی یہ ایپ مفت اور جیسی ہے ویسی ہی دی جاتی ہے، کسی ضمانت اور درستگی کے کسی وعدے کے بغیر، اس لیے جہاں بالکل درست ہونا آپ کے لیے اہم ہو، وہاں براہِ کرم صرف اسی پر بھروسہ نہ کریں۔

مفت، اور مفت ہی رہے گی

نہ کوئی پیڈ ورژن، نہ کوئی چیز تالے میں بند۔ SajdaTime امت کے لیے صدقۂ جاریہ کے طور پر مفت دی گئی ہے۔

بدلے میں میری بس ایک گزارش ہے: براہِ کرم مجھے، میرے گھر والوں اور میرے والدین کو اپنی دعاؤں میں یاد رکھیں۔ جزاک اللہ خیر۔
```

### Turkish (tr-TR), 1.8.0

**What's new** `279 / 500`

```
Yeni: sabah ve ikindi namazlarından sonra isteğe bağlı sabah ve akşam zikirleri hatırlatıcısı; dokununca Tesbih açılır. İsteğe bağlı cuma hatırlatıcısı: Cuma ya da öğle namazından bir saat önce, Kehf Suresi ile. Bugünün vakitleri resim olarak, vakit çizelgesinden paylaşmak için.
```

**Full description** `3994 / 4000`

```
SajdaTime, Sünni ve Şii Müslümanlara telefonunuzda ve Wear OS saatinizde namaz vakitleri, ezan uyarıları, kıble pusulası ve size özel namaz takibi sunar.
Türkçe, İngilizce, Arapça, Urduca, Bengalce ve Endonezce. Telefonunuzda hesaplanır, sinyal gerekmez. Reklam yok, hesap yok.

NAMAZ VAKİTLERİ VE KIBLE

• Sabah, Güneş, Öğle, İkindi, Akşam ve Yatsı, kalan süre ve değişen gökyüzü
• İsteğe bağlı Kuşluk vakti (Sünni)
• Hicri tarih (İslami takvim) ve Şii tarihler dahil yılın İslami tarihleri. Bir iki gün kaydırılabilir
• Kıble: gerçek kuzeye göre pusula, hangi yöne döneceğinizi söyler, Kâbe'ye dönünce titrer
• İslami gece yarısı, gecenin son üçte biri, vakitlerinizi hesaplayan yöntem
• Bugün ve sonraki altı günün vakit çizelgesi, ayın ya da Ramazan'ın PDF'i, bugünün vakitlerini resimle paylaşma

UYARILAR VE EZAN

• Her namaz: kapalı, bildirim ya da Sabah için yeterince yüksek alarm, uygulama kapalıyken bile.
• Sünni ve Şii için ezan ya da telefonunuzdaki herhangi bir ses. Önce dinleyin
• Namazdan 5 ila 30 dakika önce sessiz hatırlatma, sıradaki namaz için sessiz bildirim
• Her namazdaki zil uyarısını açar ya da kapatır
• Uyarı kontrolü: telefon neyi engelliyor?
• İsteğe bağlı hatırlatıcılar: sabah ve akşam zikri, cumaları Kehf Suresi

NAMAZLARIM

• Size özel: her namazı işaretleyin, haftanızı halkalar, 30 günü takvim olarak görün
• Kayıt tutar, asla yargılamaz. İsteğe bağlı seri, Duraklat, yeni telefona taşıma
• Kazası kalan oruçlar: kaza ettikçe azalan tek bir sayı
• Tesbih sayacı: 33, 99, 100 ya da hedefsiz

RAMAZAN VE BAYRAM

• Sahur ve iftar vakitleri, geri sayım, oruç süresi, Ramazan imsakiyesi, Ramazan ve Kurban Bayramı'nda tebrik
• İmsaktan 15 ila 60 dakika önce sahur hatırlatıcısı, Ramazan'da kendiliğinden açık
• Sünnet oruçtan önceki akşam isteğe bağlı hatırlatma: Pazartesi, Perşembe, Eyyâm-ı Bîz, Aşure, Arefe, Şevval

WIDGET'LAR VE WEAR OS

• Üç widget: sıradaki namaz, bugünün vakitleri, tek satırda beş vakit
• Telefonu izleyen ya da tek başına çalışan Wear OS uygulaması, saat kartı ve kıble

HERKES İÇİN

• Açık ve koyu tema, büyük yazı, ekran okuyucular

MEZHEBİNİZ, CAMİNİZ

• Sünni: Hanefi, Şafii, Maliki ve Hanbeli, her biri için İkindi kuralıyla
• Şii: Caferi (İsna Aşeriyye), doğru Akşam kuralı dahil
• 13 hesaplama yöntemi, örneğin Dünya İslam Birliği, ISNA, Ümmülkura, Diyanet, Caferi
• Caminizin cemaat (kamet) ve Cuma vakitleri
• Giriş vakitlerini camiye göre ayarla: her vakti görün, 30 dakikaya dek kaydırın veya panodaki saati girin

GİZLİLİĞİNİZ

• Satın alınacak bir şey yok, hesap yok, giriş yok
• İsteğe bağlı kullanım sayımları, siz evet demedikçe kapalı. Çökme raporu yok
• Yaklaşık konum, uygulama açıkken okunur, ya da şehrinizi yazın. Koordinatlarınız ne geliştiriciye ne de kullanım sayımlarına gider
• Şehrinizin adını telefonunuzun yer arama hizmeti (genellikle Google) bulur. Yazdığınız şehir internette orada ya da Open-Meteo'da aranır

NE OLDUĞU KONUSUNDA DÜRÜST

SajdaTime bir yardımcıdır, dinî bir otorite değildir. Telefonunuz bu vakitleri güneşin konumundan, yayımlanmış hesaplama yöntemleriyle hesaplar. Bu vakitleri hiçbir cami, âlim ya da otorite vermez. Uygulama tek bir kişi tarafından yapay zekâ yardımıyla yazıldı ve hata yapabilir. SajdaTime ile caminiz farklı söylüyorsa caminize uyun. Bir vakit ya da yön size yanlış görünürse veya emin değilseniz, lütfen onlara ya da size yol gösterebilecek ehil başka birine danışın.

Vakitler, Batoul Apps'in yaygın olarak kullanılan açık kaynaklı kütüphanesi adhan-java ile hesaplanır ve her sürümden önce bağımsız referans çizelgelerle karşılaştırılır. Yine de uygulama ücretsiz ve olduğu gibi, hiçbir garanti ve doğruluk vaadi olmadan sunulur. Bu yüzden kesinlik sizin için önemliyse lütfen yalnızca uygulamaya güvenmeyin.

ÜCRETSİZ VE ÜCRETSİZ KALACAK

Ücretli sürüm yok, kilitli hiçbir şey yok. SajdaTime, ümmet için sadaka-i câriye olarak karşılıksız sunulur.

Karşılığında tek bir şey istiyorum: lütfen beni, ailemi ve anne babamı dualarınızda anın. Allah razı olsun.
```

### Indonesian (id-ID), 1.8.0

**What's new** `249 / 500`

```
Baru: pengingat opsional dzikir pagi dan petang setelah Subuh dan Asar; ketuk untuk membuka Tasbih. Pengingat Jumat opsional satu jam sebelum salat Jumat atau Zuhur, dengan Surah Al-Kahfi. Jadwal hari ini sebagai gambar, untuk dibagikan dari Jadwal.
```

**Full description** `3997 / 4000`

```
SajdaTime: jadwal sholat (salat), pengingat adzan, kompas kiblat, dan pencatat sholat pribadi untuk Muslim Sunni dan Syiah, di ponsel dan jam Wear OS.
Bahasa Indonesia, Inggris, Arab, Urdu, Bengali, Turki. Dihitung di ponsel, tak perlu sinyal. Tanpa iklan, tanpa akun.

JADWAL SHOLAT DAN KIBLAT

• Subuh, Terbit, Zuhur, Asar, Magrib, Isya, sisa waktu, dan langit berubah
• Waktu Duha opsional (Sunni)
• Tanggal Hijriah (kalender Islam) dan tanggal Islam setahun, termasuk Syiah. Bisa digeser 1 atau 2 hari
• Kiblat: kompas utara sejati, menunjukkan arah putar, bergetar menghadap Ka'bah
• Tengah malam Islam, sepertiga malam terakhir, dan metode penghitung waktu Anda
• Jadwal 7 hari mulai hari ini, PDF sebulan atau Ramadan, dan gambar jadwal hari ini untuk dibagikan

PENGINGAT DAN ADZAN

• Tiap salat: mati, notifikasi, atau alarm cukup keras untuk Subuh, meski aplikasi ditutup.
• Adzan (azan) Sunni dan Syiah, atau suara apa pun di ponsel. Dengar dulu
• Pengingat senyap 5 sampai 30 menit sebelum sholat, notifikasi senyap sholat berikutnya
• Lonceng di tiap sholat menyalakan atau mematikan pengingat
• Cek pengingat: apa yang diblokir ponsel
• Pengingat opsional: dzikir pagi dan petang, Surah Al-Kahfi tiap Jumat

SALAT SAYA

• Pribadi: centang tiap sholat, lihat pekan ini dalam lingkaran, 30 hari dalam kalender
• Mencatat, tak pernah menghakimi. Hari beruntun opsional, Jeda, pindah ke ponsel baru
• Puasa yang perlu diganti: satu angka, berkurang tiap kali diganti
• Tasbih digital: 33, 99, 100, bebas

RAMADAN DAN HARI RAYA

• Sahur dan buka puasa, hitung mundur, lama puasa, imsakiyah Ramadan, ucapan Idul Fitri dan Idul Adha
• Pengingat sahur 15 sampai 60 menit sebelum sahur usai, otomatis aktif di Ramadan
• Pengingat opsional malam sebelum puasa sunah: Senin, Kamis, Ayyamul Bidh, Asyura, Arafah, Syawal

WIDGET DAN WEAR OS

• Tiga widget: salat berikutnya, jadwal hari ini, dan lima waktu sebaris
• Aplikasi, tile, dan kiblat Wear OS yang ikut ponsel atau mandiri

UNTUK SEMUA

• Tema terang dan gelap, teks besar, pembaca layar

MAZHAB ANDA, MASJID ANDA

• Sunni: Hanafi, Syafi'i, Maliki, dan Hanbali, aturan Asar tiap mazhab
• Syiah: Jafari (Itsna Asyariyah), aturan Magrib benar
• 13 metode hitung, termasuk Liga Muslim Dunia, Umm al-Qura, Kemenag/MUIS, Diyanet, Jafari
• Waktu berjamaah (iqamah) dan Jumat masjid Anda
• Sesuaikan waktu masuk dengan masjid: lihat tiap waktu, geser hingga 30 menit, atau salin papan masjid

PRIVASI ANDA

• Tanpa pembelian, tanpa akun, tanpa login
• Data penggunaan opsional, mati kecuali Anda setuju. Tanpa laporan crash
• Perkiraan lokasi, dibaca saat aplikasi terbuka, atau ketik kota. Koordinat Anda tak pernah dikirim ke pengembang atau data penggunaan
• Nama kota dari layanan tempat bawaan ponsel, biasanya Google. Kota yang diketik dicari online di sana, atau oleh Open-Meteo

JUJUR TENTANG APA ADANYA

SajdaTime adalah alat bantu, bukan otoritas agama. Ponsel Anda menghitung waktu ini dari posisi matahari dengan metode perhitungan yang diterbitkan. Waktu ini tidak diberikan oleh masjid, ulama, atau otoritas mana pun. Aplikasi ini ditulis oleh satu orang dengan bantuan kecerdasan buatan, dan bisa keliru. Jika SajdaTime dan masjid Anda berbeda, ikutilah masjid Anda. Jika suatu waktu atau arah tampak tidak tepat, atau Anda ragu, mohon tanyakan kepada mereka atau orang lain yang berwenang memberi nasihat.

Waktu sholat dihitung dengan adhan-java dari Batoul Apps, pustaka sumber terbuka yang banyak dipakai, dan diperiksa terhadap jadwal rujukan independen sebelum setiap rilis. Meski begitu, aplikasi ini diberikan gratis dan apa adanya, tanpa jaminan dan tanpa janji ketepatan, jadi bila ketepatan penting bagi Anda, mohon jangan hanya mengandalkan aplikasi ini.

GRATIS, DAN TETAP GRATIS

Tidak ada versi berbayar atau fitur yang dikunci. SajdaTime diberikan tanpa biaya sebagai sedekah jariah untuk umat.

Saya hanya minta satu hal sebagai balasan: mohon doakan saya, keluarga saya, dan orang tua saya. Jazakallahu khairan.
```

### Bengali (bn-BD), 1.8.0

**What's new** `208 / 500`

```
নতুন: ফজর ও আসরের পরে ঐচ্ছিক সকাল ও সন্ধ্যার জিকিরের রিমাইন্ডার; ট্যাপ করলে তাসবিহ খোলে। শুক্রবারে জুমা বা যোহরের এক ঘণ্টা আগে ঐচ্ছিক রিমাইন্ডার, সূরা কাহফসহ। আজকের সময়ের ছবি, সময়সূচি থেকে শেয়ার করার জন্য।
```

**Full description** `3990 / 4000`

```
SajdaTime সুন্নি ও শিয়া মুসলমানদের জন্য নামাজের (সালাত) সময়সূচি, আজানের অ্যালার্ট, কিবলা কম্পাস ও ব্যক্তিগত নামাজ ট্র্যাকার নিয়ে আসে, আপনার ফোন ও Wear OS ঘড়িতে।
বাংলা, ইংরেজি, আরবি, উর্দু, তুর্কি ও ইন্দোনেশীয় ভাষায়। সময় আপনার ফোনেই হিসাব হয়, অফলাইনে, নেটওয়ার্ক না থাকলেও চলে। কোনো বিজ্ঞাপন নেই, অ্যাকাউন্ট লাগে না।

নামাজের সময় ও কিবলা

• ফজর, সূর্যোদয়, যোহর, আসর, মাগরিব ও এশা, বাকি সময় ও বদলানো আকাশ
• চাশতের ঐচ্ছিক সময় (সুন্নি)
• হিজরি তারিখ (ইসলামি ক্যালেন্ডার) ও বছরের ইসলামি তারিখ, শিয়া তারিখসহ। এক বা দুই দিন এগোনো বা পেছানো যায়
• কিবলার দিক: প্রকৃত উত্তর অনুযায়ী কম্পাস, কোন দিকে ঘুরবেন বলে, কাবার দিকে মুখ করলে ভাইব্রেট করে
• ইসলামি মধ্যরাত, রাতের শেষ তৃতীয়াংশ, ও কোন পদ্ধতিতে আপনার সময় হিসাব হয়েছে
• আজ ও পরের ছয় দিনের সময়সূচি, মাস বা রমজানের PDF, আর শেয়ারের জন্য আজকের সময়ের ছবি

অ্যালার্ট ও আজান

• প্রতি ওয়াক্তে: বন্ধ, নোটিফিকেশন বা ফজরের জন্য যথেষ্ট জোরে অ্যালার্ম, অ্যাপ বন্ধ থাকলেও।
• সুন্নি ও শিয়াদের জন্য আজান (আযান), অথবা ফোনের যেকোনো শব্দ। আগে শুনে নিন
• নামাজের ৫ থেকে ৩০ মিনিট আগে শান্ত রিমাইন্ডার, আর পরের নামাজের নীরব নোটিফিকেশন
• প্রতিটি নামাজে একটি ঘণ্টা, তার অ্যালার্ট চালু বা বন্ধ করতে
• অ্যালার্ট পরীক্ষা: ফোন কী আটকে দিচ্ছে
• ঐচ্ছিক রিমাইন্ডার: সকাল ও সন্ধ্যার জিকির, শুক্রবারে সূরা কাহফ

আমার নামাজ

• ব্যক্তিগত: প্রতিটি নামাজে টিক দিন, সপ্তাহ রিংয়ে আর ৩০ দিন ক্যালেন্ডারে দেখুন
• এটি শুধু রেকর্ড রাখে, কখনও বিচার করে না। ঐচ্ছিক টানা দিন, বিরতি, আর নতুন ফোনে নেওয়া
• যে রোজাগুলো পূরণ করবেন: একটি সংখ্যা, প্রতিবার পূরণ করলে এক কমে
• তাসবিহ কাউন্টার: ৩৩, ৯৯, ১০০ বা কোনো লক্ষ্য নেই

রমজান ও ঈদ

• সাহরি (সেহরি) ও ইফতারের সময়, কাউন্টডাউন, রোজা কতক্ষণের, রমজানের সময়সূচি, আর ঈদুল ফিতর ও ঈদুল আজহায় শুভেচ্ছা
• সাহরি শেষের ১৫ থেকে ৬০ মিনিট আগে রিমাইন্ডার, রমজানে ডিফল্ট হিসেবে চালু
• সুন্নত রোজার আগের সন্ধ্যায় ঐচ্ছিক রিমাইন্ডার: সোমবার, বৃহস্পতিবার, আইয়ামে বীজ, আশুরা, আরাফা, শাওয়াল

উইজেট ও Wear OS

• তিনটি উইজেট: পরের নামাজ, আজকের সময় ও এক সারিতে পাঁচ ওয়াক্ত
• Wear OS অ্যাপ, টাইল ও কিবলা, ফোন মেনে বা নিজে নিজে চলে

সবার জন্য

• লাইট ও ডার্ক থিম, বড় লেখা ও স্ক্রিন রিডার

আপনার মাযহাব, আপনার মসজিদ

• সুন্নি: হানাফি, শাফেয়ি, মালিকি ও হাম্বলি, প্রতিটির জন্য আসরের নিয়ম
• শিয়া: জাফরি / ইসনা আশারি, মাগরিবের সঠিক নিয়মসহ
• ১৩টি গণনা পদ্ধতি, যেমন মুসলিম ওয়ার্ল্ড লীগ, ISNA, উম্মুল কুরা, করাচি, দিয়ানেত ও জাফরি
• আপনার মসজিদের জামাত (ইকামত) ও জুমার সময়
• মসজিদের শুরুর সময়ের সাথে মেলান: প্রতিটি সময় দেখুন, ৩০ মিনিট পর্যন্ত সরান বা বোর্ডের সময় নিন

আপনার গোপনীয়তা

• কেনার কিছু নেই, কোনো অ্যাকাউন্ট বা সাইন ইন নেই
• ঐচ্ছিক ব্যবহারের গণনা, রাজি না হলে বন্ধ থাকে। কোনো ক্র্যাশ রিপোর্টিং নেই
• আনুমানিক অবস্থান, অ্যাপ খোলা থাকার সময় পড়া হয়, অথবা শহরের নাম লিখুন। আপনার স্থানাঙ্ক কখনও ডেভেলপারের কাছে বা ব্যবহারের গণনায় যায় না
• শহরের নাম আসে ফোনের নিজস্ব স্থান সেবা থেকে, সাধারণত Google। আপনার লেখা শহর সেখানেই অনলাইনে খোঁজা হয়, অথবা Open-Meteo দিয়ে

এটি আসলে কী, সৎভাবে বলি

SajdaTime একটি সহায়ক, কোনো ধর্মীয় কর্তৃপক্ষ নয়। আপনার ফোন প্রকাশিত গণনা পদ্ধতি অনুযায়ী সূর্যের অবস্থান থেকে এই সময়গুলো হিসাব করে। এগুলো কোনো মসজিদ, আলেম বা কর্তৃপক্ষের দেওয়া নয়। অ্যাপটি একজন ব্যক্তি লিখেছেন, কৃত্রিম বুদ্ধিমত্তার সাহায্য নিয়ে, এবং এতে ভুল হতে পারে। SajdaTime আর আপনার মসজিদের মধ্যে অমিল হলে আপনার মসজিদকেই অনুসরণ করুন। কোনো সময় বা দিক কখনও ঠিক মনে না হলে, বা আপনি নিশ্চিত না হলে, অনুগ্রহ করে মসজিদে অথবা পরামর্শ দেওয়ার যোগ্য অন্য কাউকে জিজ্ঞেস করুন।

নামাজের সময় হিসাব করা হয় Batoul Apps নির্মিত adhan-java দিয়ে, যা বহুল ব্যবহৃত একটি ওপেন সোর্স লাইব্রেরি, এবং প্রতিটি রিলিজের আগে স্বতন্ত্র রেফারেন্স সময়সূচির সঙ্গে মিলিয়ে দেখা হয়। তবুও অ্যাপটি বিনামূল্যে এবং যেমন আছে তেমনভাবে দেওয়া হয়, কোনো ওয়ারেন্টি বা নির্ভুলতার প্রতিশ্রুতি ছাড়া, তাই আপনার কাছে যেখানে নির্ভুল হওয়া গুরুত্বপূর্ণ, সেখানে অনুগ্রহ করে শুধু এর ওপর নির্ভর করবেন না।

বিনামূল্যে, এবং বিনামূল্যেই থাকবে

কোনো পেইড সংস্করণ নেই, কিছুই তালাবদ্ধ নেই। SajdaTime উম্মাহর জন্য সদকায়ে জারিয়া হিসেবে বিনামূল্যে দেওয়া হয়েছে।

বিনিময়ে আমার একটাই অনুরোধ: অনুগ্রহ করে আপনার দোয়ায় আমাকে, আমার পরিবারকে ও আমার মা বাবাকে রাখবেন। জাযাকাল্লাহু খাইরান।
```

## 1.8.1 What's new, 1 Dec 2026 (the Qibla line). In the Play draft of 2 Dec 2026 each language carries its 1.8.0 What's new line first, then this line, because 1.8.1 replaces 1.8.0 in review (Ali's decision); every other listing text stays as it is

Translated from the 1.8.1 English in [LISTING.md](LISTING.md) by Claude, checked back against it, no native speaker review (project rule). Uses the app's own words for Qibla and the facing message. Counts include spaces.

### Arabic (ar), 1.8.1

**What's new** `175 / 500` (1 Dec 2026, from the 1.8.1 English)

```
بوصلة القبلة أكثر ثباتًا: لم تعد رسالة المعايرة تظهر وتختفي باستمرار. وما زالت تظهر فورًا قرب المغناطيس، ولا يقول التطبيق أبدًا إنك تتجه نحو الكعبة ما دامت البوصلة غير متأكدة.
```

### Urdu (ur), 1.8.1

**What's new** `200 / 500` (1 Dec 2026, from the 1.8.1 English)

```
قبلہ کمپاس اب زیادہ مستحکم: کیلیبریشن کا پیغام اب بار بار آتا جاتا نہیں۔ مقناطیس کے قریب یہ اب بھی فوراً ظاہر ہوتا ہے، اور جب تک کمپاس کو یقین نہ ہو ایپ کبھی نہیں کہتی کہ آپ کا رخ خانہ کعبہ کی طرف ہے۔
```

### Turkish (tr-TR), 1.8.1

**What's new** `187 / 500` (1 Dec 2026, from the 1.8.1 English)

```
Daha kararlı Kıble pusulası: ayar mesajı artık sürekli açılıp kapanmıyor. Bir mıknatısın yakınında yine hemen çıkar ve pusula emin değilken uygulama asla Kâbe yönüne baktığınızı söylemez.
```

### Indonesian (id-ID), 1.8.1

**What's new** `222 / 500` (1 Dec 2026, from the 1.8.1 English)

```
Kompas Kiblat lebih stabil: pesan kalibrasi tidak lagi muncul dan hilang terus-menerus. Pesan itu tetap langsung muncul di dekat magnet, dan aplikasi tidak pernah mengatakan Anda menghadap Ka'bah selama kompas belum yakin.
```

### Bengali (bn-BD), 1.8.1

**What's new** `211 / 500` (1 Dec 2026, from the 1.8.1 English)

```
কিবলা কম্পাস এখন আরও স্থির: কম্পাস ঠিক করার বার্তা আর বারবার আসা-যাওয়া করে না। চুম্বকের কাছে এটি এখনও সঙ্গে সঙ্গে দেখা দেয়, আর কম্পাস নিশ্চিত না হওয়া পর্যন্ত অ্যাপ কখনো বলে না যে আপনি কাবার দিকে মুখ করে আছেন।
```

## 1.7.1 What's new, 24 Nov 2026 (Ali's brief: one line about the widget redesign; every other listing text stays as it is)

Translated from the 1.7.1 English in [LISTING.md](LISTING.md). Each uses the widget's own name in that language (the widget picker label) and the app's words for the next and current prayer. Counts include spaces.

### Arabic (ar), 1.7.1

**What's new** `134 / 500` (24 Nov 2026, from the 1.7.1 English)

```
تصميم جديد للتطبيق المصغّر «صلوات اليوم»: عدّ تنازلي أوضح، وقائمة أهدأ تميّز الصلاة التالية والصلاة الحالية، وتخطيط يناسب النص الكبير.
```

### Urdu (ur), 1.7.1

**What's new** `167 / 500` (24 Nov 2026, from the 1.7.1 English)

```
«آج کی نمازیں» ویجٹ کا نیا ڈیزائن: زیادہ واضح الٹی گنتی، ایک زیادہ پرسکون فہرست جو اگلی اور موجودہ نماز نمایاں کرتی ہے، اور ایسی ترتیب جو بڑے متن میں بھی ٹھیک رہتی ہے۔
```

### Turkish (tr-TR), 1.7.1

**What's new** `158 / 500` (24 Nov 2026, from the 1.7.1 English)

```
Bugünün namazları widget'ı yenilendi: daha net bir geri sayım, sıradaki ve şu anki vakti işaretleyen daha sade bir liste ve büyük yazıyla da uyumlu bir düzen.
```

### Indonesian (id-ID), 1.7.1

**What's new** `193 / 500` (24 Nov 2026, from the 1.7.1 English)

```
Widget «Salat hari ini» didesain ulang: hitung mundur yang lebih jelas, daftar yang lebih tenang dengan salat berikutnya dan salat saat ini ditandai, serta tata letak yang pas untuk teks besar.
```

### Bengali (bn-BD), 1.7.1

**What's new** `143 / 500` (24 Nov 2026, from the 1.7.1 English)

```
নতুন নকশায় «আজকের নামাজ» উইজেট: আরও স্পষ্ট কাউন্টডাউন, পরের নামাজ ও চলতি ওয়াক্ত চিহ্নিত করা আরও শান্ত তালিকা, আর বড় লেখাতেও মানানসই বিন্যাস।
```

## 1.7.0 listings, 4 Nov 2026, full descriptions changed 12 Nov 2026

Translated from the 1.7.0 English in [LISTING.md](LISTING.md). The titles and short descriptions remain in the 1.6.0 sections below. Bengali uses the English phone pictures.

**Six store languages from 1.7.0 (Ali, 12 Nov 2026):** English and these five, the same six as the app. The full descriptions below carry his changes of 12 Nov (`LISTING.md` lists them): languages on the second line, the corrected Timetable bullet, the Tasbeeh bullet, "hear it first" on the adhan bullet, the old languages bullet gone.

**What's new below is the 1.7.0 text, written 13 Nov 2026 to Ali's brief of that day** (what the app adds, then fixes; accurate only; the six languages only), checked against the code and back translated by an independent Opus review, fixes applied. Ready to paste on release day.

Counts include spaces and line breaks, excluding the final line break and Markdown fences. Recounted by script on 12 Nov 2026.

| Language | Full description | What's new (13 Nov) |
|---|---:|---:|
| Arabic (ar) | 3649 / 4000 | 490 / 500 |
| Urdu (ur) | 3932 / 4000 | 484 / 500 |
| Turkish (tr-TR) | 3991 / 4000 | 475 / 500 |
| Indonesian (id-ID) | 3997 / 4000 | 489 / 500 |
| Bengali (bn-BD) | 3992 / 4000 | 451 / 500 |

### Arabic (ar), 1.7.0

**Full description** `3649 / 4000`

```
يمنحك SajdaTime مواقيت الصلاة وتنبيهات الأذان وبوصلة تحدد اتجاه القبلة ومتتبّعًا خاصًا للصلاة، للمسلمين من السنة والشيعة، على هاتفك وساعة Wear OS.
بالإنجليزية والعربية والأردية والبنغالية والتركية والإندونيسية. تُحسب المواقيت على هاتفك نفسه، لا حاجة إلى تغطية. بلا إعلانات، وبلا حساب.

مواقيت الصلاة والقبلة

• الفجر والشروق والظهر والعصر والمغرب والعشاء، والوقت المتبقي وسماء متغيّرة
• وقت الضحى اختياري (للسنة)
• التاريخ الهجري (التقويم الإسلامي) وتواريخ السنة الإسلامية، بما فيها تواريخ الشيعة، قابلة للتقديم أو التأخير يومًا أو يومين
• اتجاه القبلة: بوصلة إلى الشمال الحقيقي تخبرك إلى أي جهة تستدير، وتهتز حين تتجه نحو الكعبة
• منتصف الليل الإسلامي، والثلث الأخير من الليل، والطريقة التي حُسبت بها مواقيتك
• جدول المواقيت لليوم والأيام الستة التالية، والشهر كاملًا أو رمضان بصيغة PDF بنقرة واحدة

التنبيهات والأذان

• لكل صلاة: إيقاف، أو إشعار، أو منبّه عالٍ بما يكفي لصلاة الفجر، حتى والتطبيق مغلق.
• أذان للسنة وللشيعة، أو أي صوت على هاتفك، واستمع إليه قبل أن تختار
• تذكير هادئ قبل الصلاة بـ 5 إلى 30 دقيقة، وإشعار صامت بالصلاة التالية
• جرس على كل صلاة لتشغيل تنبيهها أو إيقافه
• فحص التنبيهات: ما الذي يحجبه هاتفك

صلواتي

• خاص بك: علّم كل صلاة، وشاهد أسبوعك في حلقات وآخر 30 يومًا في تقويم
• يسجّل ولا يحكم أبدًا. عدّ اختياري للأيام المتتالية، و«إيقاف مؤقت»، ونقله إلى هاتف جديد
• أيام صيام للقضاء: عدد واحد، ينقص واحدًا كلما عوّضت يومًا
• عدّاد تسبيح: 33 أو 99 أو 100 أو بلا هدف

رمضان والعيد

• وقتا السحور والإفطار، وعدّ تنازلي، ومدة الصيام، وإمساكية رمضان، وتهنئة في عيد الفطر وعيد الأضحى
• تذكير بالسحور قبل انتهاء وقته بـ 15 إلى 60 دقيقة، مفعّل تلقائيًا في رمضان
• تذكيرات اختيارية مساء اليوم السابق لصيام التطوع: الاثنين والخميس والأيام البيض وعاشوراء وعرفة وشوال

التطبيقات المصغّرة وساعة Wear OS

• ثلاثة تطبيقات مصغّرة: الصلاة التالية، ومواقيت اليوم، وخمس صلوات في سطر
• تطبيق Wear OS مع بطاقة وبوصلة قبلة، يتبع هاتفك أو يعمل وحده

للجميع

• مظهر فاتح وآخر داكن. ويعمل مع الخط الكبير وقارئات الشاشة

مذهبك ومسجدك

• السنة: الحنفي والشافعي والمالكي والحنبلي، مع قاعدة العصر لكل منها
• الشيعة: الجعفري / الاثنا عشري، بما في ذلك قاعدة المغرب الصحيحة
• 13 طريقة حساب: رابطة العالم الإسلامي، ISNA، أم القرى، الهيئة المصرية، كراتشي، دبي، الكويت، قطر، Kemenag/MUIS (إندونيسيا وسنغافورة)، ديانت (تركيا)، لجنة رؤية الهلال، الجعفري وطهران
• أوقات الجماعة (الإقامة) وصلاة الجمعة في مسجدك
• «طابِق أوقات الدخول مع مسجدك»: راجع كل وقت، وقدّمه أو أخّره حتى 30 دقيقة أو انقل وقت لوحة مسجدك

خصوصيتك

• لا شيء تشتريه، ولا حسابات، ولا تسجيل دخول
• إحصاءات استخدام اختيارية، متوقفة ما لم توافق. ولا تقارير أعطال
• موقع تقريبي يُقرأ والتطبيق مفتوح، أو اكتب اسم بلدتك بدلًا منه. ولا تصل إحداثياتك أبدًا إلى المطوّر ولا إلى إحصاءات الاستخدام
• يأتي اسم بلدتك من خدمة الأماكن في هاتفك، وهي Google في الغالب. والبلدة التي تكتبها يُبحث عنها عبر الإنترنت هناك، أو عبر Open-Meteo

بصراحة: ما هو هذا التطبيق

تطبيق SajdaTime مساعد، وليس مرجعًا دينيًا. يحسب هاتفك هذه الأوقات من موقع الشمس باستخدام طرق حساب منشورة، ولا يقدّمها أي مسجد أو عالم أو جهة. التطبيق من عمل شخص واحد، بمساعدة الذكاء الاصطناعي، وقد يقع فيه الخطأ. وحيث يختلف SajdaTime ومسجدك، فاتبع مسجدك. وإن بدا لك يومًا وقت أو اتجاه غير صحيح، أو لم تكن متأكدًا، فالرجاء أن تسألهم أو تسأل شخصًا آخر مؤهلًا لينصحك.

تُحسب مواقيت الصلاة بمكتبة adhan-java من Batoul Apps، وهي مكتبة مفتوحة المصدر واسعة الاستخدام، وتُقارَن المواقيت بجداول مرجعية مستقلة قبل كل إصدار. ومع ذلك يُقدَّم التطبيق مجانًا وكما هو، دون أي ضمان ودون أي وعد بالدقة، فحيث تهمّك الدقة التامة، فالرجاء ألا تعتمد عليه وحده.

مجاني، وسيبقى مجانيًا

لا نسخة مدفوعة، ولا اشتراك، ولا شيء مقفل. يُقدَّم SajdaTime مجانًا صدقةً جاريةً للأمة.

لا أطلب في المقابل إلا شيئًا واحدًا: أرجو أن تذكرني وعائلتي ووالديّ في دعائك. جزاكم الله خيرًا.
```

**What's new** `490 / 500` (13 Nov 2026, from the 1.7.0 English; reviewed)

```
جديد: عدّاد «التسبيح» في «صلواتي». يعرض «جدول المواقيت» اليوم والأيام الستة التالية، و«حفظ بصيغة PDF» يُخرج الشهر كله بلمسة واحدة. التطبيقات المصغّرة بتصميمها الجديد تُبرز الصلاة الحالية كما في «المواقيت». وفي «المواقيت» أيضًا الوقت المتبقي وشريط السماء ووقت الضحى الاختياري. عقرب القبلة يشير الآن إلى الكعبة. استمع إلى الصوت قبل اختياره.
إصلاحات: في «القبلة» صار مقدار الاستدارة يتّفق دائمًا مع الاتجاه المعروض، وتطلب معايرة البوصلة حين لا يمكن الوثوق بقراءتها، بدل أن تشير إلى اتجاه خاطئ.
```

### Urdu (ur), 1.7.0

**Full description** `3932 / 4000`

```
آپ کے فون اور Wear OS گھڑی پر SajdaTime سنی اور شیعہ مسلمانوں کو نماز کے اوقات، اذان کے الرٹ، قبلہ نما اور نجی نماز ٹریکر دیتی ہے۔
انگریزی، عربی، اردو، بنگالی، ترکی اور انڈونیشی میں۔ اوقات آپ کے فون پر ہی نکالے جاتے ہیں، سگنل کی ضرورت نہیں۔ نہ اشتہارات، نہ اکاؤنٹ۔

نماز کے اوقات اور قبلہ

• فجر، طلوع آفتاب، ظہر، عصر، مغرب اور عشاء، باقی وقت اور بدلتا آسمان
• چاشت کا اختیاری وقت (سنی)
• ہجری تاریخ (اسلامی کیلنڈر) اور سال کی اسلامی تاریخیں، شیعہ تاریخوں سمیت۔ ایک دو دن آگے پیچھے کر سکتے ہیں
• قبلہ رخ: اصل شمال کے مطابق قبلہ نما، جو مڑنے کی سمت بتائے اور کعبہ کی طرف رخ ہوتے ہی وائبریٹ کرے
• اسلامی آدھی رات، رات کی آخری تہائی، اور آپ کے اوقات کس طریقے سے نکلے
• آج اور اگلے چھ دن کا اوقات نامہ، اور پورے مہینے یا رمضان کا PDF ایک ہی ٹیپ میں

الرٹ اور اذان

• ہر نماز کے لیے: بند، اطلاع، یا فجر کے لیے کافی تیز الارم، ایپ بند ہو تب بھی۔
• سنی اور شیعہ کے لیے اذان، یا آپ کے فون کی کوئی بھی آواز، چننے سے پہلے سن لیں
• نماز سے 5 سے 30 منٹ پہلے دھیمی یاددہانی، اور اگلی نماز کی خاموش اطلاع
• ہر نماز پر گھنٹی، جس سے اس کا الرٹ آن یا بند ہو
• الرٹ کی جانچ: فون کیا روک رہا ہے

میری نمازیں

• نجی: ہر نماز پر نشان لگائیں، اپنا ہفتہ دائروں میں اور 30 دن کیلنڈر میں دیکھیں
• یہ صرف ریکارڈ رکھتا ہے، کبھی فیصلہ نہیں کرتا۔ اختیاری لگاتار دن، روکیں، اور نئے فون پر منتقلی
• قضا روزے: ایک ہی گنتی، ہر روزہ رکھنے پر ایک کم
• تسبیح کاؤنٹر: 33، 99، 100 یا کوئی ہدف نہیں

رمضان اور عید

• سحری اور افطار کے اوقات، الٹی گنتی، روزے کا دورانیہ، رمضان کا اوقات نامہ، اور عید الفطر اور عید الاضحیٰ پر مبارکباد
• سحری ختم ہونے سے 15 سے 60 منٹ پہلے سحری کی یاددہانی، رمضان میں خود بخود آن
• سنت روزے سے ایک شام پہلے اختیاری یاددہانی: پیر، جمعرات، ایامِ بیض، عاشورہ، عرفہ، شوال

ویجٹ اور Wear OS

• تین ویجٹ: اگلی نماز، آج کے اوقات اور ایک قطار میں پانچ نمازیں
• Wear OS ایپ، ٹائل اور قبلہ جو فون کے ساتھ یا بغیر چلتی ہیں

سب کے لیے

• روشن اور گہرا تھیم۔ بڑے حروف اور اسکرین ریڈر کے ساتھ کام کرتی ہے

آپ کا مسلک، آپ کی مسجد

• سنی: حنفی، شافعی، مالکی اور حنبلی، ہر ایک کے لیے عصر کا اصول
• شیعہ: جعفری / اثنا عشری، مغرب کے درست اصول سمیت
• حساب کے 13 طریقے: مسلم ورلڈ لیگ، ISNA، ام القریٰ، مصری، کراچی، دبئی، کویت، قطر، Kemenag/MUIS، دیانت، مون سائٹنگ کمیٹی، جعفری اور تہران
• آپ کی مسجد کے جماعت (اقامت) اور جمعہ کے اوقات
• «شروع کے اوقات اپنی مسجد سے ملائیں»: ہر نماز کا وقت دیکھیں، اسے 30 منٹ تک آگے پیچھے کریں یا مسجد کے بورڈ سے وقت لیں

آپ کی پرائیویسی

• نہ خریدنے کو کچھ، نہ اکاؤنٹ، نہ سائن اِن
• استعمال کے اختیاری اعداد و شمار، جو آپ کے ہاں کہے بغیر بند رہتے ہیں۔ کوئی کریش رپورٹنگ نہیں
• اندازاً مقام، جو ایپ کھلی ہونے پر ہی دیکھا جاتا ہے، یا اس کی جگہ اپنے شہر کا نام لکھیں۔ آپ کے کوآرڈینیٹس نہ کبھی ڈویلپر کو جاتے ہیں نہ استعمال کے اعداد و شمار میں
• شہر کا نام آپ کے فون کی مقام سروس سے آتا ہے، جو عموماً Google ہوتی ہے۔ آپ کا لکھا ہوا شہر وہیں، یا Open-Meteo کے ذریعے، آن لائن تلاش کیا جاتا ہے

یہ ایپ کیا ہے، سچ سچ

یاد رہے کہ SajdaTime ایک مددگار ہے، کوئی دینی اتھارٹی نہیں۔ آپ کا فون یہ اوقات سورج کی پوزیشن سے، شائع شدہ حسابی طریقوں کے ذریعے نکالتا ہے، اور یہ کسی مسجد، عالم یا اتھارٹی کے فراہم کردہ نہیں۔ یہ ایپ ایک شخص نے مصنوعی ذہانت کی مدد سے بنائی ہے، اور اس میں غلطی ہو سکتی ہے۔ جہاں SajdaTime اور آپ کی مسجد میں اختلاف ہو، وہاں اپنی مسجد کی پیروی کریں۔ اگر کبھی کوئی وقت یا سمت درست نہ لگے، یا آپ کو یقین نہ ہو، تو براہِ کرم اپنی مسجد سے یا کسی اور اہل شخص سے پوچھ لیں جو آپ کی رہنمائی کر سکے۔

نماز کے اوقات Batoul Apps کی adhan-java سے نکالے جاتے ہیں، جو وسیع پیمانے پر استعمال ہونے والی اوپن سورس لائبریری ہے، اور ہر نئے ورژن سے پہلے انہیں آزاد حوالہ جاتی نقشوں سے جانچا جاتا ہے۔ پھر بھی یہ ایپ مفت اور جیسی ہے ویسی ہی دی جاتی ہے، کسی ضمانت اور درستگی کے کسی وعدے کے بغیر، اس لیے جہاں بالکل درست ہونا آپ کے لیے اہم ہو، وہاں براہِ کرم صرف اسی پر بھروسہ نہ کریں۔

مفت، اور مفت ہی رہے گی

نہ کوئی پیڈ ورژن، نہ سبسکرپشن، نہ کوئی چیز تالے میں بند۔ SajdaTime امت کے لیے صدقۂ جاریہ کے طور پر مفت دی گئی ہے۔

بدلے میں میری بس ایک گزارش ہے: براہِ کرم مجھے، میرے گھر والوں اور میرے والدین کو اپنی دعاؤں میں یاد رکھیں۔ جزاک اللہ خیر۔
```

**What's new** `484 / 500` (13 Nov 2026, from the 1.7.0 English; reviewed)

```
نیا: «میری نمازیں» میں «تسبیح» کاؤنٹر۔ «اوقات نامہ» آج اور اگلے چھ دن دکھاتا ہے، اور «PDF محفوظ کریں» ایک ٹیپ میں پورا مہینہ بنا دیتا ہے۔ نئے ڈیزائن کے ویجٹ بھی «اوقات» کی طرح موجودہ نماز نمایاں کرتے ہیں۔ اوقات میں باقی وقت، آسمان کی پٹی اور چاشت کا اختیاری وقت۔ قبلہ کی سوئی اب خانہ کعبہ کی طرف اشارہ کرتی ہے۔ آواز چننے سے پہلے سن لیں۔
درستیاں: قبلہ میں مڑنے کے درجے اور رخ اب ہمیشہ آپس میں ملتے ہیں، اور کمپاس پر بھروسا نہ ہو سکے تو غلط سمت دکھانے کے بجائے کیلیبریٹ کرنے کو کہتا ہے۔
```

### Turkish (tr-TR), 1.7.0

**Full description** `3991 / 4000`

```
SajdaTime, Sünni ve Şii Müslümanlara telefonunuzda ve Wear OS saatinizde namaz vakitleri, ezan uyarıları, kıble pusulası ve size özel namaz takibi sunar.
Türkçe, İngilizce, Arapça, Urduca, Bengalce ve Endonezce. Telefonunuzda hesaplanır, sinyal gerekmez. Reklam yok, hesap yok.

NAMAZ VAKİTLERİ VE KIBLE

• Sabah, Güneş, Öğle, İkindi, Akşam ve Yatsı, kalan süre ve değişen gökyüzü
• İsteğe bağlı Kuşluk vakti (Sünni)
• Hicri tarih (İslami takvim) ve Şii tarihler dahil yılın İslami tarihleri. Bir iki gün kaydırılabilir
• Kıble: gerçek kuzeye göre pusula, hangi yöne döneceğinizi söyler, Kâbe'ye dönünce titrer
• İslami gece yarısı, gecenin son üçte biri, vakitlerinizi hesaplayan yöntem
• Bugün ve sonraki altı günün vakit çizelgesi, tek dokunuşla tüm ayın ya da Ramazan'ın PDF'i

UYARILAR VE EZAN

• Her namaz: kapalı, bildirim ya da Sabah için yeterince yüksek alarm, uygulama kapalıyken bile.
• Sünni ve Şii için ezan ya da telefonunuzdaki herhangi bir ses. Önce dinleyin
• Namazdan 5 ila 30 dakika önce sessiz hatırlatma, sıradaki namaz için sessiz bildirim
• Her namazdaki zil uyarısını açar ya da kapatır
• Uyarı kontrolü: telefon neyi engelliyor?

NAMAZLARIM

• Size özel: her namazı işaretleyin, haftanızı halkalar, 30 günü takvim olarak görün
• Kayıt tutar, asla yargılamaz. İsteğe bağlı seri, Duraklat, yeni telefona taşıma
• Kazası kalan oruçlar: kaza ettikçe azalan tek bir sayı
• Tesbih sayacı: 33, 99, 100 ya da hedefsiz

RAMAZAN VE BAYRAM

• Sahur ve iftar vakitleri, geri sayım, oruç süresi, Ramazan imsakiyesi, Ramazan ve Kurban Bayramı'nda tebrik
• İmsaktan 15 ila 60 dakika önce sahur hatırlatıcısı, Ramazan'da kendiliğinden açık
• Sünnet oruçtan önceki akşam isteğe bağlı hatırlatma: Pazartesi, Perşembe, Eyyâm-ı Bîz, Aşure, Arefe, Şevval

WIDGET'LAR VE WEAR OS

• Üç widget: sıradaki namaz, bugünün vakitleri, tek satırda beş vakit
• Telefonu izleyen ya da tek başına çalışan Wear OS uygulaması, saat kartı ve kıble

HERKES İÇİN

• Açık ve koyu tema, büyük yazı, ekran okuyucular

MEZHEBİNİZ, CAMİNİZ

• Sünni: Hanefi, Şafii, Maliki ve Hanbeli, her biri için İkindi kuralıyla
• Şii: Caferi (İsna Aşeriyye), doğru Akşam kuralı dahil
• 13 hesaplama yöntemi: Dünya İslam Birliği, ISNA, Ümmülkura, Mısır, Karaçi, Dubai, Kuveyt, Katar, Kemenag/MUIS, Diyanet, Moonsighting Committee, Caferi ve Tahran
• Caminizin cemaat (kamet) ve Cuma vakitleri
• Giriş vakitlerini camiye göre ayarla: her vakti görün, 30 dakikaya dek kaydırın veya panodaki saati girin

GİZLİLİĞİNİZ

• Satın alınacak bir şey yok, hesap yok, giriş yok
• İsteğe bağlı kullanım sayımları, siz evet demedikçe kapalı. Çökme raporu yok
• Yaklaşık konum, uygulama açıkken okunur, ya da şehrinizi yazın. Koordinatlarınız ne geliştiriciye ne de kullanım sayımlarına gider
• Şehrinizin adını telefonunuzun yer arama hizmeti (genellikle Google) bulur. Yazdığınız şehir internette orada ya da Open-Meteo'da aranır

NE OLDUĞU KONUSUNDA DÜRÜST

SajdaTime bir yardımcıdır, dinî bir otorite değildir. Telefonunuz bu vakitleri güneşin konumundan, yayımlanmış hesaplama yöntemleriyle hesaplar. Bu vakitleri hiçbir cami, âlim ya da otorite vermez. Uygulama tek bir kişi tarafından yapay zekâ yardımıyla yazıldı ve hata yapabilir. SajdaTime ile caminiz farklı söylüyorsa caminize uyun. Bir vakit ya da yön size yanlış görünürse veya emin değilseniz, lütfen onlara ya da size yol gösterebilecek ehil başka birine danışın.

Vakitler, Batoul Apps'in yaygın olarak kullanılan açık kaynaklı kütüphanesi adhan-java ile hesaplanır ve her sürümden önce bağımsız referans çizelgelerle karşılaştırılır. Yine de uygulama ücretsiz ve olduğu gibi, hiçbir garanti ve doğruluk vaadi olmadan sunulur. Bu yüzden kesinlik sizin için önemliyse lütfen yalnızca uygulamaya güvenmeyin.

ÜCRETSİZ VE ÜCRETSİZ KALACAK

Ücretli sürüm yok, abonelik yok, kilitli hiçbir şey yok. SajdaTime, ümmet için sadaka-i câriye olarak karşılıksız sunulur.

Karşılığında tek bir şey istiyorum: lütfen beni, ailemi ve anne babamı dualarınızda anın. Allah razı olsun.
```

**What's new** `475 / 500` (13 Nov 2026, from the 1.7.0 English; reviewed)

```
Yeni: Namazlarım'da Tesbih sayacı. Vakit çizelgesi bugünü ve sonraki altı günü gösterir; PDF olarak kaydet tek dokunuşla bütün ayı hazırlar. Yeni tasarımlı widget'lar da Vakitler gibi şu anki namazı öne çıkarır. Vakitler'de kalan süre, gökyüzü şeridi ve isteğe bağlı Kuşluk vakti. Kıble ibresi artık Kâbe'yi gösterir. Sesi seçmeden önce dinleyin.
Düzeltmeler: Kıble'de dönüş ve yön artık hep birbirini tutar; pusulaya güvenilemediğinde yanlış yön göstermek yerine ayar ister.
```

### Indonesian (id-ID), 1.7.0

**Full description** `3997 / 4000`

```
SajdaTime: jadwal sholat (salat), pengingat adzan, kompas kiblat, dan pencatat sholat pribadi untuk Muslim Sunni dan Syiah, di ponsel dan jam Wear OS.
Bahasa Indonesia, Inggris, Arab, Urdu, Bengali, Turki. Dihitung di ponsel, tak perlu sinyal. Tanpa iklan, tanpa akun.

JADWAL SHOLAT DAN KIBLAT

• Subuh, Terbit, Zuhur, Asar, Magrib, Isya, sisa waktu, dan langit berubah
• Waktu Duha opsional (Sunni)
• Tanggal Hijriah (kalender Islam) dan tanggal Islam setahun, termasuk Syiah. Bisa digeser satu atau dua hari
• Kiblat: kompas utara sejati, menunjukkan arah putar, bergetar menghadap Ka'bah
• Tengah malam Islam, sepertiga malam terakhir, dan metode penghitung waktu Anda
• Jadwal 7 hari mulai hari ini, PDF sebulan atau Ramadan sekali ketuk

PENGINGAT DAN ADZAN

• Tiap salat: mati, notifikasi, atau alarm cukup keras untuk Subuh, meski aplikasi ditutup.
• Adzan (azan) Sunni dan Syiah, atau suara apa pun di ponsel. Dengar dulu
• Pengingat senyap 5 sampai 30 menit sebelum sholat, notifikasi senyap sholat berikutnya
• Lonceng di tiap sholat menyalakan atau mematikan pengingat
• Cek pengingat: apa yang diblokir ponsel

SALAT SAYA

• Pribadi: centang tiap sholat, lihat pekan ini dalam lingkaran, 30 hari dalam kalender
• Mencatat, tak pernah menghakimi. Hari beruntun opsional, Jeda, pindah ke ponsel baru
• Puasa yang perlu diganti: satu angka, berkurang tiap kali diganti
• Tasbih digital: 33, 99, 100, bebas

RAMADAN DAN HARI RAYA

• Sahur dan buka puasa, hitung mundur, lama puasa, imsakiyah Ramadan, ucapan Idul Fitri dan Idul Adha
• Pengingat sahur 15 sampai 60 menit sebelum sahur usai, otomatis aktif di Ramadan
• Pengingat opsional malam sebelum puasa sunah: Senin, Kamis, Ayyamul Bidh, Asyura, Arafah, Syawal

WIDGET DAN WEAR OS

• Tiga widget: salat berikutnya, jadwal hari ini, dan lima waktu sebaris
• Aplikasi, tile, dan kiblat Wear OS yang ikut ponsel atau mandiri

UNTUK SEMUA

• Tema terang dan gelap, teks besar, pembaca layar

MAZHAB ANDA, MASJID ANDA

• Sunni: Hanafi, Syafi'i, Maliki, dan Hanbali, aturan Asar tiap mazhab
• Syiah: Jafari (Itsna Asyariyah), aturan Magrib benar
• 13 metode perhitungan: Liga Muslim Dunia, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Kemenag/MUIS, Diyanet, Moonsighting Committee, Jafari, dan Teheran
• Waktu berjamaah (iqamah) dan Jumat masjid Anda
• Sesuaikan waktu masuk dengan masjid: lihat tiap waktu, geser hingga 30 menit, atau salin waktu di papan masjid

PRIVASI ANDA

• Tanpa pembelian, tanpa akun, tanpa login
• Data penggunaan opsional, mati kecuali Anda setuju. Tanpa laporan crash
• Perkiraan lokasi, dibaca saat aplikasi terbuka, atau ketik kota. Koordinat Anda tak pernah dikirim ke pengembang atau data penggunaan
• Nama kota dari layanan tempat bawaan ponsel, biasanya Google. Kota yang diketik dicari online di sana, atau oleh Open-Meteo

JUJUR TENTANG APA ADANYA

SajdaTime adalah alat bantu, bukan otoritas agama. Ponsel Anda menghitung waktu ini dari posisi matahari dengan metode perhitungan yang diterbitkan. Waktu ini tidak diberikan oleh masjid, ulama, atau otoritas mana pun. Aplikasi ini ditulis oleh satu orang dengan bantuan kecerdasan buatan, dan bisa keliru. Jika SajdaTime dan masjid Anda berbeda, ikutilah masjid Anda. Jika suatu waktu atau arah tampak tidak tepat, atau Anda ragu, mohon tanyakan kepada mereka atau orang lain yang berwenang memberi nasihat.

Waktu sholat dihitung dengan adhan-java dari Batoul Apps, pustaka sumber terbuka yang banyak dipakai, dan diperiksa terhadap jadwal rujukan independen sebelum setiap rilis. Meski begitu, aplikasi ini diberikan gratis dan apa adanya, tanpa jaminan dan tanpa janji ketepatan, jadi bila ketepatan penting bagi Anda, mohon jangan hanya mengandalkan aplikasi ini.

GRATIS, DAN TETAP GRATIS

Tidak ada versi berbayar, langganan, atau fitur yang dikunci. SajdaTime diberikan tanpa biaya sebagai sedekah jariah untuk umat.

Saya hanya minta satu hal sebagai balasan: mohon doakan saya, keluarga saya, dan orang tua saya. Jazakallahu khairan.
```

**What's new** `489 / 500` (13 Nov 2026, from the 1.7.0 English; reviewed)

```
Baru: penghitung Tasbih di Salat saya. Jadwal menampilkan hari ini dan enam hari berikutnya; Simpan PDF membuat sebulan penuh dengan sekali ketuk. Widget berdesain baru menandai salat saat ini, seperti Waktu. Di Waktu ada sisa waktu, pita langit, dan Duha opsional. Jarum Kiblat kini menunjuk Ka'bah. Dengarkan suara sebelum memilihnya.
Perbaikan: di Kiblat, angka putar dan arah hadap kini selalu cocok, dan jika kompas tidak dapat dipercaya, meminta kalibrasi, bukan menunjuk arah salah.
```

### Bengali (bn-BD), 1.7.0

**Full description** `3992 / 4000`

```
SajdaTime সুন্নি ও শিয়া মুসলমানদের জন্য নামাজের (সালাত) সময়সূচি, আজানের অ্যালার্ট, কিবলা কম্পাস ও ব্যক্তিগত নামাজ ট্র্যাকার নিয়ে আসে, আপনার ফোন ও Wear OS ঘড়িতে।
বাংলা, ইংরেজি, আরবি, উর্দু, তুর্কি ও ইন্দোনেশীয় ভাষায়। সময় আপনার ফোনেই হিসাব হয়, অফলাইনে, নেটওয়ার্ক না থাকলেও চলে। কোনো বিজ্ঞাপন নেই, অ্যাকাউন্ট লাগে না।

নামাজের সময় ও কিবলা

• ফজর, সূর্যোদয়, যোহর, আসর, মাগরিব ও এশা, বাকি সময় ও বদলানো আকাশ
• চাশতের ঐচ্ছিক সময় (সুন্নি)
• হিজরি তারিখ (ইসলামি ক্যালেন্ডার) ও বছরের ইসলামি তারিখ, শিয়া তারিখসহ। এক বা দুই দিন এগোনো বা পেছানো যায়
• কিবলার দিক: প্রকৃত উত্তর অনুযায়ী কম্পাস, কোন দিকে ঘুরবেন বলে, কাবার দিকে মুখ করলে ভাইব্রেট করে
• ইসলামি মধ্যরাত, রাতের শেষ তৃতীয়াংশ, ও কোন পদ্ধতিতে আপনার সময় হিসাব হয়েছে
• আজ ও পরের ছয় দিনের সময়সূচি, আর এক ট্যাপে পুরো মাস বা রমজানের PDF

অ্যালার্ট ও আজান

• প্রতি ওয়াক্তে: বন্ধ, নোটিফিকেশন বা ফজরের জন্য যথেষ্ট জোরে অ্যালার্ম, অ্যাপ বন্ধ থাকলেও।
• সুন্নি ও শিয়াদের জন্য আজান (আযান), অথবা ফোনের যেকোনো শব্দ। আগে শুনে নিন
• নামাজের ৫ থেকে ৩০ মিনিট আগে শান্ত রিমাইন্ডার, আর পরের নামাজের নীরব নোটিফিকেশন
• প্রতিটি নামাজে একটি ঘণ্টা, তার অ্যালার্ট চালু বা বন্ধ করতে
• অ্যালার্ট পরীক্ষা: ফোন কী আটকে দিচ্ছে

আমার নামাজ

• ব্যক্তিগত: প্রতিটি নামাজে টিক দিন, সপ্তাহ রিংয়ে আর ৩০ দিন ক্যালেন্ডারে দেখুন
• এটি শুধু রেকর্ড রাখে, কখনও বিচার করে না। ঐচ্ছিক টানা দিন, বিরতি, আর নতুন ফোনে নেওয়া
• যে রোজাগুলো পূরণ করবেন: একটি সংখ্যা, প্রতিবার পূরণ করলে এক কমে
• তাসবিহ কাউন্টার: ৩৩, ৯৯, ১০০ বা কোনো লক্ষ্য নেই

রমজান ও ঈদ

• সাহরি (সেহরি) ও ইফতারের সময়, কাউন্টডাউন, রোজা কতক্ষণের, রমজানের সময়সূচি, আর ঈদুল ফিতর ও ঈদুল আজহায় শুভেচ্ছা
• সাহরি শেষের ১৫ থেকে ৬০ মিনিট আগে রিমাইন্ডার, রমজানে ডিফল্ট হিসেবে চালু
• সুন্নত রোজার আগের সন্ধ্যায় ঐচ্ছিক রিমাইন্ডার: সোমবার, বৃহস্পতিবার, আইয়ামে বীজ, আশুরা, আরাফা, শাওয়াল

উইজেট ও Wear OS

• তিনটি উইজেট: পরের নামাজ, আজকের সময় ও এক সারিতে পাঁচ ওয়াক্ত
• Wear OS অ্যাপ, টাইল ও কিবলা, ফোন মেনে বা নিজে নিজে চলে

সবার জন্য

• লাইট ও ডার্ক থিম, বড় লেখা ও স্ক্রিন রিডার

আপনার মাযহাব, আপনার মসজিদ

• সুন্নি: হানাফি, শাফেয়ি, মালিকি ও হাম্বলি, প্রতিটির জন্য আসরের নিয়ম
• শিয়া: জাফরি / ইসনা আশারি, মাগরিবের সঠিক নিয়মসহ
• ১৩টি গণনা পদ্ধতি: মুসলিম ওয়ার্ল্ড লীগ, ISNA, উম্মুল কুরা, মিশরীয়, করাচি, দুবাই, কুয়েত, কাতার, Kemenag/MUIS, দিয়ানেত, মুনসাইটিং কমিটি, জাফরি ও তেহরান
• আপনার মসজিদের জামাত (ইকামত) ও জুমার সময়
• মসজিদের শুরুর সময়ের সাথে মেলান: প্রতিটি সময় দেখুন, ৩০ মিনিট পর্যন্ত সরান বা বোর্ডের সময় নিন

আপনার গোপনীয়তা

• কেনার কিছু নেই, কোনো অ্যাকাউন্ট বা সাইন ইন নেই
• ঐচ্ছিক ব্যবহারের গণনা, রাজি না হলে বন্ধ থাকে। কোনো ক্র্যাশ রিপোর্টিং নেই
• আনুমানিক অবস্থান, অ্যাপ খোলা থাকার সময় পড়া হয়, অথবা শহরের নাম লিখুন। আপনার স্থানাঙ্ক কখনও ডেভেলপারের কাছে বা ব্যবহারের গণনায় যায় না
• শহরের নাম আসে ফোনের নিজস্ব স্থান সেবা থেকে, সাধারণত Google। আপনার লেখা শহর সেখানেই অনলাইনে খোঁজা হয়, অথবা Open-Meteo দিয়ে

এটি আসলে কী, সৎভাবে বলি

SajdaTime একটি সহায়ক, কোনো ধর্মীয় কর্তৃপক্ষ নয়। আপনার ফোন প্রকাশিত গণনা পদ্ধতি অনুযায়ী সূর্যের অবস্থান থেকে এই সময়গুলো হিসাব করে। এগুলো কোনো মসজিদ, আলেম বা কর্তৃপক্ষের দেওয়া নয়। অ্যাপটি একজন ব্যক্তি লিখেছেন, কৃত্রিম বুদ্ধিমত্তার সাহায্য নিয়ে, এবং এতে ভুল হতে পারে। SajdaTime আর আপনার মসজিদের মধ্যে অমিল হলে আপনার মসজিদকেই অনুসরণ করুন। কোনো সময় বা দিক কখনও ঠিক মনে না হলে, বা আপনি নিশ্চিত না হলে, অনুগ্রহ করে মসজিদে অথবা পরামর্শ দেওয়ার যোগ্য অন্য কাউকে জিজ্ঞেস করুন।

নামাজের সময় হিসাব করা হয় Batoul Apps নির্মিত adhan-java দিয়ে, যা বহুল ব্যবহৃত একটি ওপেন সোর্স লাইব্রেরি, এবং প্রতিটি রিলিজের আগে স্বতন্ত্র রেফারেন্স সময়সূচির সঙ্গে মিলিয়ে দেখা হয়। তবুও অ্যাপটি বিনামূল্যে এবং যেমন আছে তেমনভাবে দেওয়া হয়, কোনো ওয়ারেন্টি বা নির্ভুলতার প্রতিশ্রুতি ছাড়া, তাই আপনার কাছে যেখানে নির্ভুল হওয়া গুরুত্বপূর্ণ, সেখানে অনুগ্রহ করে শুধু এর ওপর নির্ভর করবেন না।

বিনামূল্যে, এবং বিনামূল্যেই থাকবে

কোনো পেইড সংস্করণ নেই, সাবস্ক্রিপশন নেই, কিছুই তালাবদ্ধ নেই। SajdaTime উম্মাহর জন্য সদকায়ে জারিয়া হিসেবে বিনামূল্যে দেওয়া হয়েছে।

বিনিময়ে আমার একটাই অনুরোধ: অনুগ্রহ করে আপনার দোয়ায় আমাকে, আমার পরিবারকে ও আমার মা বাবাকে রাখবেন। জাযাকাল্লাহু খাইরান।
```

**What's new** `451 / 500` (13 Nov 2026, from the 1.7.0 English; reviewed)

```
নতুন: «আমার নামাজ»-এ তাসবিহ কাউন্টার। সময়সূচিতে আজ ও পরের ছয় দিন; «PDF হিসেবে সেভ করুন» এক ট্যাপে পুরো মাস তৈরি করে। নতুন নকশার উইজেটেও সময় ট্যাবের মতো চলতি ওয়াক্ত চিহ্নিত থাকে। সময় ট্যাবে বাকি সময়, আকাশের ফালি ও চাশতের ঐচ্ছিক সময়। কিবলার কাঁটা এখন কাবার দিকে নির্দেশ করে। বেছে নেওয়ার আগে আওয়াজ শুনে নিন।
ঠিক করা হয়েছে: কিবলায় ঘোরার মাপ ও মুখের দিক এখন সবসময় মেলে, আর কম্পাসের রিডিং ভরসাযোগ্য না হলে ভুল দিক না দেখিয়ে কম্পাস ঠিক করতে বলে।
```

## 1.6.0 listings, LIVE by 11 Nov 2026 (Ali saw the update that day; the public page dates the release "Updated on 2 Nov 2026", the day it was submitted, HANDOVER lesson 110); checked signed out 13 Nov 2026 in all eight languages: the live text is the text below; written 25 Oct 2026, updated in place on 2 Nov 2026; superseded when 1.7.0 goes live (the removal of Malay, French and Hindi is part of the 1.7.0 submission, still in review; until then their 1.6.0 text stays live)

Built from the owner approved English 1.6.0 listing (`LISTING.md`, "1.6.0 listing"), the same way 1.5.0 was: each
language's 1.5.0 text is the starting point, and only what the English changed was changed, keeping the existing wording
wherever the meaning stayed the same. **What changed in every full description:** a new section after alerts and adhan
(My prayers: a private tracker for this week and the last 30 days, kept on the phone; your mosque's jama'ah (iqamah) and
Jumu'ah times under each prayer; a bell on each prayer), the Hijri bullet now names the Islamic dates of the year, the PDF
bullet is now the timetable for this month and next and for Ramadan, the widgets bullet names the five prayer strip, and
**the "coming soon to Chrome and Edge" line is removed in all eight** (owner's decision, 25 Oct 2026; put it back only when
the extension is published, in the same edit as the English). Arabic had room and changed nothing else. The other seven
cut what the English cut to fit 4000: the separate "namaz, salah or salat" paragraph is folded into the first one,
"wherever you are", "for your location", "Home screen", "matching the app's theme" and "in summer" went, the usage counts
line lost "that you control in Settings", and the privacy policy line and a few others lost words. Never cut: the disclaimer, the coordinates
sentence, the place service line (shortened, claim unchanged), every method name, "Wear OS" in Latin. **HONEST and FREE
are byte for byte the 1.5.0 text in every language** (checked by script: the 1.6.0 block ends with exactly the 1.5.0
block's text from the HONEST heading on). Indonesian, Malay and French still leave out the far north bullet. Malay,
French and Hindi still say the app itself is not in their language. **30 Oct 2026, Bengali joined the app:** every
language line now names Bengali; the Bengali listing's line no longer says "not in Bengali" (it had become false) and
its What's new opens "অ্যাপ এখন বাংলায়।" (the app is now in Bengali), "প্রতিদিনের কার্ডে" cut to fit, as in English. To fit,
Turkish "telefonun dilini izler" became "telefonu izler", Malay "Turki dan" became "Turki," and "dalam" "di", French
"L'appli est en" became "Appli en" and "pas en" "sans". Other What's new texts unchanged (Bengali matters to their readers
less than the 500 limit allows).

**30 Oct 2026, night: the eight full descriptions were rewritten** from the new whole app English Ali approved that day ("Yes, use it", in `LISTING.md`, "1.6.0 full description, APPROVED"), by his hard rule that every release's listing sells the whole app first (§5.38). New against the 25 Oct text: Fasts to make up, the My prayers section (records, never judges, an optional streak, Pause, moving to a new phone by file), Match your mosque, the 13 methods, two of the three widgets with the town. Fasts to make up uses the app's own label in Arabic «أيام صيام للقضاء» and Urdu «قضا روزے» (the "no qada" rule is for prayers). HONEST and FREE stay byte for byte the 1.5.0 text. An independent Opus back translation review passed all eight; three fixes applied: French (the Hijri shift read as "copy the date"), Malay (which widgets show the town), Indonesian ("bulan depan"). The paragraph above describes the 25 Oct text and is history. Short descriptions and What's new unchanged.

**2 Nov 2026: the eight full descriptions and What's new were updated to the English Ali approved that day** (`LISTING.md`, "1.6.0 full description and What's new, LIVE", approved 2 Nov 2026), as a diff against the 30 Oct text, keeping every other translated line. Added in all eight: a line for Islamic midnight, the last third of the night and which method made your times (the app's own terms: منتصف الليل الإسلامي / اسلامی آدھی رات / İslami gece yarısı / Tengah malam Islam / ইসলামি মধ্যরাত; Malay, French and Hindi follow their own listing words); an Alert check line after the bell (app terms: «فحص التنبيهات» / الرٹ کی جانچ / Uyarı kontrolü / Cek pengingat / অ্যালার্ট পরীক্ষা; Malay "Semakan peringatan", French "Contrôle des alertes", Hindi "अलर्ट जाँच"); a line for optional reminders the evening before a Sunnah fast (Mondays, Thursdays, White Days, Ashura, Arafah, Shawwal, in each app language's own names). What's new is rewritten to match the new English and now ends with "Now in Bengali" before the mosque line (Bengali keeps its opening "অ্যাপ এখন বাংলায়।" in front, as before). Every trim the English made was applied: the timetable and PDF line (a day, a week, the month or Ramadan), "included" and "the prayers you choose" and "correct" (Sunni Asr only, the Shia Maghrib "correct" stays) and "under each prayer" dropped, the widgets line without the town, "set for your school" and the far north Fajr and Isha claim dropped, **the Cloud backup is off line dropped (the English dropped it to fit; `docs/privacy.html` still says it)**, tracker lines shortened ("you pray" and "a file" gone). Further tightening, no claim changed, to fit 4000 and 500 in Turkish, Indonesian, Malay, French. HONEST and FREE are still byte for byte the 1.5.0 text (checked by script). Counts are Python `len`, newlines counted, no final newline. **Translated by Claude; needs the independent review and `translation-ledger.py stamp` before paste (not stamped here).**

**Titles are unchanged.** Short descriptions add the tracker in each market's own word, with no price or promotion word;
"private" is untested in this field, as in English, so if Play shows the "may not be promoted" notice, go back to that
language's 1.5.0 short description. **What's new** is new for every language (1.5.0 had it only in Urdu, Turkish,
Indonesian and Arabic); no Turkey line. Arabic, Urdu, Turkish and Indonesian use the app's own words: «صلواتي» / میری نمازیں
/ Namazlarım / Salat saya (My prayers), جدول المواقيت / اوقات نامہ / Vakit çizelgesi / Jadwal (Timetable), الجماعة / جماعت /
cemaat / berjamaah (jama'ah), آخر 30 يومًا / پچھلے 30 دن / Son 30 gün / 30 hari terakhir (Last 30 days). Every jama'ah sentence
says "add", so the times read as the user's own, never a feed.

Translated by Claude and back translated by the same session (the owner's rule of 9 Oct 2026, no native speaker review);
back translations, word choices and the measured counts are in `docs/translation/store-listing-1.6.0.md`. Counts are
Python `len`, newlines counted, no final newline. Check Play's own counter when pasting.

| Language | Title | Short | Full | What's new |
|---|---|---|---|---|
| Arabic (ar) | 30 (unchanged) | 69 / 80 | 3632 / 4000 | 456 / 500 |
| Urdu (ur) | 30 (unchanged) | 75 / 80 | 3946 / 4000 | 480 / 500 |
| Turkish (tr-TR) | 26 (unchanged) | 80 / 80 | 3999 / 4000 | 489 / 500 |
| Indonesian (id-ID) | 24 (unchanged) | 80 / 80 | 3999 / 4000 | 497 / 500 |
| Malay (ms-MY) | 30 (unchanged) | 76 / 80 | 3995 / 4000 | 494 / 500 |
| Bengali (bn-BD) | 27 (unchanged) | 76 / 80 | 3996 / 4000 | 497 / 500 |
| French (fr-FR) | 29 (unchanged) | 77 / 80 | 3998 / 4000 | 499 / 500 |
| Hindi (hi-IN) | 23 (unchanged) | 80 / 80 | 3980 / 4000 | 499 / 500 |

### Arabic (ar), 1.6.0

Search phrases this listing targets: مواقيت الصلاة · اوقات الصلاة · اتجاه القبلة · تطبيق مواقيت الصلاة بدون نت · متتبع الصلاة

**Title** `30 / 30` (unchanged from 1.5.0)
```
SajdaTime: مواقيت الصلاة، قبلة
```

**Short description** `69 / 80`. Adds "ومتتبّع خاص للصلاة" (a private prayer tracker). Drops "للسنة والشيعة" (for Sunni and Shia), as the English did; with it the line is 84. Sunni and Shia stay in the full description's first line.
```
أوقات الصلاة والأذان والقبلة بدون نت، ومتتبّع خاص للصلاة، مع Wear OS.
```

**Full description** `3632 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3603)
```
يمنحك SajdaTime مواقيت الصلاة وتنبيهات الأذان وبوصلة تحدد اتجاه القبلة ومتتبّعًا خاصًا للصلاة، للمسلمين من السنة والشيعة، على هاتفك وساعة Wear OS.
تُحسب المواقيت على هاتفك نفسه، لا حاجة إلى تغطية. بلا إعلانات، وبلا حساب.

مواقيت الصلاة والقبلة

• الفجر والشروق والظهر والعصر والمغرب والعشاء، مع عدّ تنازلي مباشر وسماء متغيّرة
• التاريخ الهجري (التقويم الإسلامي) والتواريخ الإسلامية على مدار العام، مع تواريخ الشيعة
• اتجاه القبلة: بوصلة إلى الشمال الحقيقي تخبرك إلى أي جهة تستدير، وتهتز حين تتجه نحو الكعبة
• منتصف الليل الإسلامي، والثلث الأخير من الليل، والطريقة التي حُسبت بها مواقيتك
• جدول المواقيت لهذا الشهر والشهر الذي يليه، وPDF ليوم أو أسبوع أو الشهر أو رمضان

التنبيهات والأذان

• لكل صلاة: إيقاف، أو إشعار، أو منبّه عالٍ بما يكفي لصلاة الفجر، حتى والتطبيق مغلق. والتشغيل في الوضع الصامت إن شئت
• أذان للسنة وللشيعة، أو أي صوت على هاتفك
• تذكير هادئ قبل الصلاة بـ 5 إلى 30 دقيقة، وإشعار صامت بالصلاة التالية
• جرس على كل صلاة لتشغيل تنبيهها أو إيقافه
• «فحص التنبيهات»: ما الذي يحجبه هاتفك، مع زر لإصلاحه

صلواتي

• خاص بك: علّم كل صلاة، وشاهد أسبوعك في حلقات وآخر 30 يومًا في تقويم
• يسجّل ولا يحكم أبدًا. عدّ اختياري للأيام المتتالية، و«إيقاف مؤقت»، ونقله إلى هاتف جديد
• أيام صيام للقضاء: عدد واحد، ينقص واحدًا كلما عوّضت يومًا

رمضان والعيد

• وقتا السحور والإفطار، وعدّ تنازلي، ومدة الصيام، وإمساكية رمضان، وتهنئة في عيد الفطر وعيد الأضحى
• تذكير بالسحور قبل انتهاء وقته بـ 15 إلى 60 دقيقة، مفعّل تلقائيًا في رمضان
• تذكيرات اختيارية مساء اليوم السابق لصيام التطوع: الاثنين والخميس والأيام البيض وعاشوراء وعرفة وشوال

التطبيقات المصغّرة وساعة Wear OS

• ثلاثة تطبيقات مصغّرة: عدّ تنازلي، ومواقيت اليوم، والصلوات الخمس في سطر واحد
• تطبيق Wear OS مع بطاقة وبوصلة قبلة، يتبع هاتفك أو يعمل وحده

للجميع

• الإنجليزية والعربية والأردية والبنغالية والتركية والإندونيسية، تختار اللغة في التطبيق أو يتبع لغة هاتفك
• مظهر فاتح وآخر داكن. ويعمل مع الخط الكبير وقارئات الشاشة

مذهبك ومسجدك

• السنة: الحنفي والشافعي والمالكي والحنبلي، مع قاعدة العصر لكل منها
• الشيعة: الجعفري / الاثنا عشري، بما في ذلك قاعدة المغرب الصحيحة
• 13 طريقة حساب: رابطة العالم الإسلامي، ISNA، أم القرى، الهيئة المصرية، كراتشي، دبي، الكويت، قطر، Kemenag/MUIS (إندونيسيا وسنغافورة)، ديانت (تركيا)، لجنة رؤية الهلال، الجعفري وطهران
• أوقات الجماعة (الإقامة) وصلاة الجمعة في مسجدك
• «طابِق مسجدك»: قدّم أي صلاة أو أخّرها حتى 30 دقيقة أو انقل لوحة مسجدك، أو قدّم التاريخ الهجري أو أخّره يومًا أو يومين

خصوصيتك

• لا شيء تشتريه، ولا حسابات، ولا تسجيل دخول
• إحصاءات استخدام اختيارية، متوقفة ما لم توافق. ولا تقارير أعطال
• موقع تقريبي يُقرأ والتطبيق مفتوح، أو اكتب اسم بلدتك بدلًا منه. ولا تصل إحداثياتك أبدًا إلى المطوّر ولا إلى إحصاءات الاستخدام
• يأتي اسم بلدتك من خدمة الأماكن في هاتفك، وهي Google في الغالب. والبلدة التي تكتبها يُبحث عنها عبر الإنترنت هناك، أو عبر Open-Meteo

بصراحة: ما هو هذا التطبيق

تطبيق SajdaTime مساعد، وليس مرجعًا دينيًا. يحسب هاتفك هذه الأوقات من موقع الشمس باستخدام طرق حساب منشورة، ولا يقدّمها أي مسجد أو عالم أو جهة. التطبيق من عمل شخص واحد، بمساعدة الذكاء الاصطناعي، وقد يقع فيه الخطأ. وحيث يختلف SajdaTime ومسجدك، فاتبع مسجدك. وإن بدا لك يومًا وقت أو اتجاه غير صحيح، أو لم تكن متأكدًا، فالرجاء أن تسألهم أو تسأل شخصًا آخر مؤهلًا لينصحك.

تُحسب مواقيت الصلاة بمكتبة adhan-java من Batoul Apps، وهي مكتبة مفتوحة المصدر واسعة الاستخدام، وتُقارَن المواقيت بجداول مرجعية مستقلة قبل كل إصدار. ومع ذلك يُقدَّم التطبيق مجانًا وكما هو، دون أي ضمان ودون أي وعد بالدقة، فحيث تهمّك الدقة التامة، فالرجاء ألا تعتمد عليه وحده.

مجاني، وسيبقى مجانيًا

لا نسخة مدفوعة، ولا اشتراك، ولا شيء مقفل. يُقدَّم SajdaTime مجانًا صدقةً جاريةً للأمة.

لا أطلب في المقابل إلا شيئًا واحدًا: أرجو أن تذكرني وعائلتي ووالديّ في دعائك. جزاكم الله خيرًا.
```

**What's new** `456 / 500` (2 Nov 2026, rewritten to the approved English; was 459)
```
«أوقات الليل»: منتصف الليل الإسلامي والثلث الأخير من الليل. «فحص التنبيهات»: اعرف ما يحجبه هاتفك. تذكيرات اختيارية قبل صيام التطوع. «صلواتي»: سجل خاص لصلواتك، محفوظ على هاتفك. جرس على كل صلاة يشغّل تنبيهها أو يوقفه. «جدول المواقيت» مع الحفظ بصيغة PDF. أضف أوقات الجماعة والجمعة في مسجدك. التاريخ الهجري يفتح التواريخ الإسلامية للعام. والقبلة تخبرك إلى أي جهة تستدير. ودجة جديدة للصلوات الخمس في سطر. والتطبيق الآن بالبنغالية. وحيث يختلف مسجدك، فاتبع مسجدك.
```

### Urdu (ur), 1.6.0

Search phrases this listing targets: نماز کے اوقات · نماز کا وقت · قبلہ رخ · نماز کا وقت حنفی · اوقات نماز · نماز ٹریکر

**Title** `30 / 30` (unchanged from 1.5.0)
```
SajdaTime: نماز کے اوقات، قبلہ
```

**Short description** `75 / 80`. Adds "نجی نماز ٹریکر" (private namaz tracker). Keeps Sunni and Shia, which still fit.
```
آف لائن اوقات نماز، اذان، قبلہ اور نجی نماز ٹریکر، سنی و شیعہ، Wear OS ایپ۔
```

**Full description** `3946 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3975)
```
آپ کے فون اور Wear OS گھڑی پر SajdaTime سنی اور شیعہ مسلمانوں کو نماز کے اوقات، اذان کے الرٹ، قبلہ نما اور نجی نماز ٹریکر دیتی ہے۔
اوقات آپ کے فون پر ہی نکالے جاتے ہیں، سگنل کی ضرورت نہیں۔ نہ اشتہارات، نہ اکاؤنٹ۔

نماز کے اوقات اور قبلہ

• فجر، طلوع آفتاب، ظہر، عصر، مغرب اور عشاء، لمحہ بہ لمحہ الٹی گنتی اور بدلتا آسمان
• ہجری تاریخ (اسلامی کیلنڈر) اور سال بھر کی اسلامی تاریخیں، شیعہ تاریخوں سمیت
• قبلہ رخ: اصل شمال کے مطابق قبلہ نما، جو مڑنے کی سمت بتائے اور کعبہ کی طرف رخ ہوتے ہی وائبریٹ کرے
• اسلامی آدھی رات، رات کی آخری تہائی، اور آپ کے اوقات کس طریقے سے نکلے
• اس مہینے اور اگلے مہینے کا اوقات نامہ، اور ایک دن، ایک ہفتے، مہینے یا رمضان کا PDF

الرٹ اور اذان

• ہر نماز کے لیے: کچھ نہیں، اطلاع، یا فجر کے لیے کافی تیز الارم، چاہے ایپ بند ہو۔ چاہیں تو سائلنٹ پر بھی بجائیں
• سنی اور شیعہ کے لیے اذان، یا آپ کے فون کی کوئی بھی آواز
• نماز سے 5 سے 30 منٹ پہلے دھیمی یاددہانی، اور اگلی نماز کی خاموش اطلاع
• ہر نماز پر گھنٹی، جس سے اس کا الرٹ آن یا بند ہو
• الرٹ کی جانچ: آپ کا فون کیا روک رہا ہے، اور ٹھیک کرنے کا بٹن

میری نمازیں

• نجی: ہر نماز پر نشان لگائیں، اپنا ہفتہ دائروں میں اور 30 دن کیلنڈر میں دیکھیں
• یہ صرف ریکارڈ رکھتا ہے، کبھی فیصلہ نہیں کرتا۔ اختیاری لگاتار دن، روکیں، اور نئے فون پر منتقلی
• قضا روزے: ایک ہی گنتی، ہر روزہ رکھنے پر ایک کم

رمضان اور عید

• سحری اور افطار کے اوقات، الٹی گنتی، روزے کا دورانیہ، رمضان کا اوقات نامہ، اور عید الفطر اور عید الاضحیٰ پر مبارکباد
• سحری ختم ہونے سے 15 سے 60 منٹ پہلے سحری کی یاددہانی، رمضان میں خود بخود آن
• سنت روزے سے ایک شام پہلے اختیاری یاددہانی: پیر، جمعرات، ایامِ بیض، عاشورہ، عرفہ، شوال

ویجٹ اور Wear OS

• تین ویجٹ: الٹی گنتی، آج کے اوقات، اور ایک قطار میں پانچ نمازیں
• Wear OS ایپ، ٹائل اور قبلہ جو فون کے ساتھ یا بغیر چلتی ہیں

سب کے لیے

• انگریزی، عربی، اردو، بنگالی، ترکی اور انڈونیشی، ایپ میں منتخب کریں یا فون کی زبان کے مطابق
• روشن اور گہرا تھیم۔ بڑے حروف اور اسکرین ریڈر کے ساتھ کام کرتی ہے

آپ کا مسلک، آپ کی مسجد

• سنی: حنفی، شافعی، مالکی اور حنبلی، ہر ایک کے لیے عصر کا اصول
• شیعہ: جعفری / اثنا عشری، مغرب کے درست اصول سمیت
• حساب کے 13 طریقے: مسلم ورلڈ لیگ، ISNA، ام القریٰ، مصری، کراچی، دبئی، کویت، قطر، Kemenag/MUIS، دیانت، مون سائٹنگ کمیٹی، جعفری اور تہران
• آپ کی مسجد کے جماعت (اقامت) اور جمعہ کے اوقات
• «اپنی مسجد سے ملائیں»: کسی نماز کو 30 منٹ تک آگے پیچھے کریں یا اپنی مسجد کا بورڈ نقل کریں، یا اسلامی تاریخ ایک دو دن آگے پیچھے کریں

آپ کی پرائیویسی

• نہ خریدنے کو کچھ، نہ اکاؤنٹ، نہ سائن اِن
• استعمال کے اختیاری اعداد و شمار، جو آپ کے ہاں کہے بغیر بند رہتے ہیں۔ کوئی کریش رپورٹنگ نہیں
• اندازاً مقام، جو ایپ کھلی ہونے پر ہی دیکھا جاتا ہے، یا اس کی جگہ اپنے شہر کا نام لکھیں۔ آپ کے کوآرڈینیٹس نہ کبھی ڈویلپر کو جاتے ہیں نہ استعمال کے اعداد و شمار میں
• شہر کا نام آپ کے فون کی مقام سروس سے آتا ہے، جو عموماً Google ہوتی ہے۔ آپ کا لکھا ہوا شہر وہیں، یا Open-Meteo کے ذریعے، آن لائن تلاش کیا جاتا ہے

یہ ایپ کیا ہے، سچ سچ

یاد رہے کہ SajdaTime ایک مددگار ہے، کوئی دینی اتھارٹی نہیں۔ آپ کا فون یہ اوقات سورج کی پوزیشن سے، شائع شدہ حسابی طریقوں کے ذریعے نکالتا ہے، اور یہ کسی مسجد، عالم یا اتھارٹی کے فراہم کردہ نہیں۔ یہ ایپ ایک شخص نے مصنوعی ذہانت کی مدد سے بنائی ہے، اور اس میں غلطی ہو سکتی ہے۔ جہاں SajdaTime اور آپ کی مسجد میں اختلاف ہو، وہاں اپنی مسجد کی پیروی کریں۔ اگر کبھی کوئی وقت یا سمت درست نہ لگے، یا آپ کو یقین نہ ہو، تو براہِ کرم اپنی مسجد سے یا کسی اور اہل شخص سے پوچھ لیں جو آپ کی رہنمائی کر سکے۔

نماز کے اوقات Batoul Apps کی adhan-java سے نکالے جاتے ہیں، جو وسیع پیمانے پر استعمال ہونے والی اوپن سورس لائبریری ہے، اور ہر نئے ورژن سے پہلے انہیں آزاد حوالہ جاتی نقشوں سے جانچا جاتا ہے۔ پھر بھی یہ ایپ مفت اور جیسی ہے ویسی ہی دی جاتی ہے، کسی ضمانت اور درستگی کے کسی وعدے کے بغیر، اس لیے جہاں بالکل درست ہونا آپ کے لیے اہم ہو، وہاں براہِ کرم صرف اسی پر بھروسہ نہ کریں۔

مفت، اور مفت ہی رہے گی

نہ کوئی پیڈ ورژن، نہ سبسکرپشن، نہ کوئی چیز تالے میں بند۔ SajdaTime امت کے لیے صدقۂ جاریہ کے طور پر مفت دی گئی ہے۔

بدلے میں میری بس ایک گزارش ہے: براہِ کرم مجھے، میرے گھر والوں اور میرے والدین کو اپنی دعاؤں میں یاد رکھیں۔ جزاک اللہ خیر۔
```

**What's new** `480 / 500` (2 Nov 2026, rewritten to the approved English; was 494)
```
رات کے اوقات: اسلامی آدھی رات اور رات کی آخری تہائی۔ الرٹ کی جانچ: دیکھیں فون کیا روک رہا ہے۔ سنت روزوں سے پہلے اختیاری یاددہانی۔ میری نمازیں: نمازوں کا نجی ریکارڈ، فون پر ہی محفوظ۔ ہر نماز پر گھنٹی اس کا الرٹ آن یا بند کرتی ہے۔ اوقات نامہ، PDF محفوظ کریں۔ اپنی مسجد کے جماعت اور جمعہ کے اوقات شامل کریں۔ ہجری تاریخ سے سال کی اسلامی تاریخیں کھلتی ہیں۔ قبلہ بتاتا ہے کہ کس طرف مڑیں۔ پانچ نمازوں کی ویجٹ پٹی۔ ایپ اب بنگالی میں بھی۔ جہاں آپ کی مسجد مختلف ہو، اپنی مسجد کی پیروی کریں۔
```

### Turkish (tr-TR), 1.6.0

Search phrases this listing targets: namaz vakitleri · ezan vakti · kıble · namaz uygulaması internetsiz · imsakiye · namaz takibi

**Title** `26 / 30` (unchanged from 1.5.0)
```
SajdaTime: Namaz Vakitleri
```

**Short description** `80 / 80`. Adds "size özel namaz takibi" (prayer tracking just for you). Drops "Sünni ve Şii için", as the English did.
```
İnternetsiz namaz vakitleri, ezan, kıble ve size özel namaz takibi. Wear OS ile.
```

**Full description** `3999 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3986)
```
SajdaTime, Sünni ve Şii Müslümanlara telefonunuzda ve Wear OS saatinizde namaz vakitleri, ezan uyarıları, kıble pusulası ve size özel namaz takibi sunar.
Telefonunuzda hesaplanır, sinyal gerekmez. Reklam yok, hesap yok.

NAMAZ VAKİTLERİ VE KIBLE

• Sabah, Güneş, Öğle, İkindi, Akşam ve Yatsı, canlı geri sayım ve değişen gökyüzü
• Hicri tarih (İslami takvim) ve yılın İslami tarihleri, Şii tarihleri dahil
• Kıble: gerçek kuzeye göre pusula, hangi yöne döneceğinizi söyler, Kâbe'ye dönünce titrer
• İslami gece yarısı, gecenin son üçte biri, vakitlerinizi hesaplayan yöntem
• Bu ayın ve gelecek ayın vakit çizelgesi, bir günün, bir haftanın, ayın ya da Ramazan'ın PDF'i

UYARILAR VE EZAN

• Her namaz: yok, bildirim ya da Sabah için yeterince yüksek alarm, uygulama kapalıyken bile. Dilerseniz Sessizdeyken de çal
• Sünni ve Şii için ezan ya da telefonunuzdaki herhangi bir ses
• Namazdan 5 ila 30 dakika önce sessiz hatırlatma, sıradaki namaz için sessiz bildirim
• Her namazdaki zil uyarısını açar ya da kapatır
• Uyarı kontrolü: telefonunuzun neyi engellediğini gösterir, düzeltme düğmesiyle

NAMAZLARIM

• Size özel: her namazı işaretleyin, haftanızı halkalar, 30 günü takvim olarak görün
• Kayıt tutar, asla yargılamaz. İsteğe bağlı seri, Duraklat, yeni telefona taşıma
• Kazası kalan oruçlar: kaza ettikçe azalan tek bir sayı

RAMAZAN VE BAYRAM

• Sahur ve iftar vakitleri, geri sayım, oruç süresi, Ramazan imsakiyesi, Ramazan ve Kurban Bayramı'nda tebrik
• İmsaktan 15 ila 60 dakika önce sahur hatırlatıcısı, Ramazan'da kendiliğinden açık
• Sünnet oruçtan önceki akşam isteğe bağlı hatırlatma: Pazartesi, Perşembe, Eyyâm-ı Bîz, Aşure, Arefe, Şevval

WIDGET'LAR VE WEAR OS

• Üç widget: geri sayım, bugünün vakitleri ve tek satırda beş vakit
• Telefonu izleyen ya da tek başına çalışan Wear OS uygulaması, saat kartı ve kıble

HERKES İÇİN

• Türkçe, İngilizce, Arapça, Urduca, Bengalce ve Endonezce, uygulamadan seçilir ya da telefonu izler
• Açık ve koyu tema, büyük yazı, ekran okuyucular

MEZHEBİNİZ, CAMİNİZ

• Sünni: Hanefi, Şafii, Maliki ve Hanbeli, her biri için İkindi kuralıyla
• Şii: Caferi (İsna Aşeriyye), doğru Akşam kuralı dahil
• 13 hesaplama yöntemi: Dünya İslam Birliği, ISNA, Ümmülkura, Mısır, Karaçi, Dubai, Kuveyt, Katar, Kemenag/MUIS, Diyanet, Moonsighting Committee, Caferi ve Tahran
• Caminizin cemaat (kamet) ve Cuma vakitleri
• Camiye göre ayarla: bir vakti 30 dakikaya kadar kaydırın, panodaki saati girin ya da Hicri tarihi bir iki gün kaydırın

GİZLİLİĞİNİZ

• Satın alınacak bir şey yok, hesap yok, giriş yok
• İsteğe bağlı kullanım sayımları, siz evet demedikçe kapalı. Çökme raporu yok
• Yaklaşık konum, uygulama açıkken okunur, ya da şehrinizi yazın. Koordinatlarınız ne geliştiriciye ne de kullanım sayımlarına gider
• Şehrinizin adını telefonunuzun yer arama hizmeti (genellikle Google) bulur. Yazdığınız şehir internette orada ya da Open-Meteo'da aranır

NE OLDUĞU KONUSUNDA DÜRÜST

SajdaTime bir yardımcıdır, dinî bir otorite değildir. Telefonunuz bu vakitleri güneşin konumundan, yayımlanmış hesaplama yöntemleriyle hesaplar. Bu vakitleri hiçbir cami, âlim ya da otorite vermez. Uygulama tek bir kişi tarafından yapay zekâ yardımıyla yazıldı ve hata yapabilir. SajdaTime ile caminiz farklı söylüyorsa caminize uyun. Bir vakit ya da yön size yanlış görünürse veya emin değilseniz, lütfen onlara ya da size yol gösterebilecek ehil başka birine danışın.

Vakitler, Batoul Apps'in yaygın olarak kullanılan açık kaynaklı kütüphanesi adhan-java ile hesaplanır ve her sürümden önce bağımsız referans çizelgelerle karşılaştırılır. Yine de uygulama ücretsiz ve olduğu gibi, hiçbir garanti ve doğruluk vaadi olmadan sunulur. Bu yüzden kesinlik sizin için önemliyse lütfen yalnızca uygulamaya güvenmeyin.

ÜCRETSİZ VE ÜCRETSİZ KALACAK

Ücretli sürüm yok, abonelik yok, kilitli hiçbir şey yok. SajdaTime, ümmet için sadaka-i câriye olarak karşılıksız sunulur.

Karşılığında tek bir şey istiyorum: lütfen beni, ailemi ve anne babamı dualarınızda anın. Allah razı olsun.
```

**What's new** `489 / 500` (2 Nov 2026, rewritten to the approved English; was 498)
```
Gece vakitleri: İslami gece yarısı, gecenin son üçte biri. Uyarı kontrolü: telefonun neyi engellediğini görün. Sünnet oruçlardan önce isteğe bağlı hatırlatma. Namazlarım: size özel kayıt, telefonunuzda. Her namazdaki zil uyarısını açar ya da kapatır. Vakit çizelgesi, PDF kaydıyla. Caminizin cemaat ve Cuma vakitlerini ekleyin. Hicri tarih yılın İslami tarihlerini açar. Kıble hangi yöne döneceğinizi söyler. Beş vakit widget şeridi. Artık Bengalce de var. Caminiz farklıysa caminize uyun.
```

### Indonesian (id-ID), 1.6.0

Search phrases this listing targets: jadwal sholat · waktu sholat · arah kiblat · adzan · jadwal imsakiyah · pencatat sholat

**Title** `24 / 30` (unchanged from 1.5.0)
```
SajdaTime: Jadwal Sholat
```

**Short description** `80 / 80`. Adds "pencatat sholat pribadi" (private prayer tracker). Drops "Sunni dan Syiah", as the English did.
```
Jadwal sholat offline, adzan, arah kiblat, dan pencatat sholat pribadi. Wear OS.
```

**Full description** `3999 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3999)
```
SajdaTime: jadwal sholat (salat), pengingat adzan, kompas kiblat, dan pencatat sholat pribadi untuk Muslim Sunni dan Syiah, di ponsel dan jam Wear OS.
Dihitung di ponsel, tak perlu sinyal. Tanpa iklan, tanpa akun.

JADWAL SHOLAT DAN KIBLAT

• Subuh, Terbit, Zuhur, Asar, Magrib, Isya, hitung mundur langsung, langit berubah
• Tanggal Hijriah (kalender Islam) dan tanggal Islam setahun, termasuk Syiah
• Kiblat: kompas utara sejati, menunjukkan arah putar, bergetar menghadap Ka'bah
• Tengah malam Islam, sepertiga malam terakhir, dan metode penghitung waktu Anda
• Jadwal bulan ini dan depan, PDF sehari, sepekan, sebulan, atau Ramadan

PENGINGAT DAN ADZAN

• Tiap sholat: mati, notifikasi, atau alarm cukup keras untuk Subuh, walau aplikasi ditutup. Bunyikan saat senyap jika mau
• Adzan (azan) Sunni dan Syiah, atau suara apa pun di ponsel
• Pengingat senyap 5 sampai 30 menit sebelum sholat, notifikasi senyap sholat berikutnya
• Lonceng di tiap sholat menyalakan atau mematikan pengingat
• Cek pengingat: apa yang diblokir ponsel Anda, dengan tombol perbaikan

SALAT SAYA

• Pribadi: centang tiap sholat, lihat pekan ini dalam lingkaran, 30 hari dalam kalender
• Mencatat, tak pernah menghakimi. Hari beruntun opsional, Jeda, pindah ke ponsel baru
• Puasa yang perlu diganti: satu angka, berkurang tiap kali diganti

RAMADAN DAN HARI RAYA

• Sahur dan buka puasa, hitung mundur, lama puasa, imsakiyah Ramadan, ucapan Idul Fitri dan Idul Adha
• Pengingat sahur 15 sampai 60 menit sebelum sahur usai, otomatis aktif di Ramadan
• Pengingat opsional malam sebelum puasa sunah: Senin, Kamis, Ayyamul Bidh, Asyura, Arafah, Syawal

WIDGET DAN WEAR OS

• Tiga widget: hitung mundur, jadwal hari ini, dan lima waktu sebaris
• Aplikasi, tile, dan kiblat Wear OS yang ikut ponsel atau mandiri

UNTUK SEMUA

• Bahasa Indonesia, Inggris, Arab, Urdu, Bengali, dan Turki, pilih di aplikasi atau ikut ponsel
• Tema terang dan gelap, teks besar, pembaca layar

MAZHAB ANDA, MASJID ANDA

• Sunni: Hanafi, Syafi'i, Maliki, dan Hanbali, aturan Asar tiap mazhab
• Syiah: Jafari (Itsna Asyariyah), aturan Magrib benar
• 13 metode perhitungan: Liga Muslim Dunia, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Kemenag/MUIS, Diyanet, Moonsighting Committee, Jafari, dan Teheran
• Waktu berjamaah (iqamah) dan Jumat masjid Anda
• Sesuaikan dengan masjid: geser waktu hingga 30 menit atau salin papan masjid, atau geser tanggal Hijriah sehari dua

PRIVASI ANDA

• Tanpa pembelian, tanpa akun, tanpa login
• Data penggunaan opsional, mati kecuali Anda setuju. Tanpa laporan crash
• Perkiraan lokasi, dibaca saat aplikasi terbuka, atau ketik kota. Koordinat Anda tak pernah dikirim ke pengembang atau data penggunaan
• Nama kota dari layanan tempat bawaan ponsel, biasanya Google. Kota yang diketik dicari online di sana, atau oleh Open-Meteo

JUJUR TENTANG APA ADANYA

SajdaTime adalah alat bantu, bukan otoritas agama. Ponsel Anda menghitung waktu ini dari posisi matahari dengan metode perhitungan yang diterbitkan. Waktu ini tidak diberikan oleh masjid, ulama, atau otoritas mana pun. Aplikasi ini ditulis oleh satu orang dengan bantuan kecerdasan buatan, dan bisa keliru. Jika SajdaTime dan masjid Anda berbeda, ikutilah masjid Anda. Jika suatu waktu atau arah tampak tidak tepat, atau Anda ragu, mohon tanyakan kepada mereka atau orang lain yang berwenang memberi nasihat.

Waktu sholat dihitung dengan adhan-java dari Batoul Apps, pustaka sumber terbuka yang banyak dipakai, dan diperiksa terhadap jadwal rujukan independen sebelum setiap rilis. Meski begitu, aplikasi ini diberikan gratis dan apa adanya, tanpa jaminan dan tanpa janji ketepatan, jadi bila ketepatan penting bagi Anda, mohon jangan hanya mengandalkan aplikasi ini.

GRATIS, DAN TETAP GRATIS

Tidak ada versi berbayar, langganan, atau fitur yang dikunci. SajdaTime diberikan tanpa biaya sebagai sedekah jariah untuk umat.

Saya hanya minta satu hal sebagai balasan: mohon doakan saya, keluarga saya, dan orang tua saya. Jazakallahu khairan.
```

**What's new** `497 / 500` (2 Nov 2026, rewritten to the approved English; was 496)
```
Waktu malam: tengah malam Islam dan sepertiga malam terakhir. Cek pengingat: apa yang diblokir ponsel. Pengingat opsional sebelum puasa sunah. Salat saya: catatan salat pribadi, tersimpan di ponsel. Lonceng di tiap salat menyalakan atau mematikan pengingat. Jadwal dengan Simpan PDF. Tambah waktu berjamaah dan Jumat masjid Anda. Tanggal Hijriah membuka tanggal Islam setahun. Kiblat menunjukkan arah putar. Widget baris lima waktu. Kini dalam Bengali. Jika masjid Anda berbeda, ikuti masjid Anda.
```

### Malay (ms-MY), 1.6.0

Search phrases this listing targets: waktu solat · arah kiblat · jadual waktu solat · azan · penjejak solat

**Title** `30 / 30` (unchanged from 1.5.0)
```
SajdaTime: Waktu Solat, Kiblat
```

**Short description** `76 / 80`. Adds "penjejak solat peribadi" (private prayer tracker). Drops "untuk Sunni dan Syiah", as the English did.
```
Waktu solat, azan, arah kiblat dan penjejak solat peribadi, juga di Wear OS.
```

**Full description** `3996 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3996)
```
SajdaTime memberi waktu solat, peringatan azan, kompas kiblat dan penjejak solat peribadi untuk Muslim Sunni dan Syiah di telefon dan jam Wear OS.
Dikira di telefon, tidak perlu isyarat. Tiada iklan, tiada akaun.

WAKTU SOLAT DAN KIBLAT

• Subuh, Syuruk, Zohor, Asar, Maghrib dan Isyak, kiraan detik langsung dan langit berubah
• Tarikh Hijrah (kalendar Islam) dan tarikh Islam setahun, termasuk Syiah
• Arah kiblat: kompas utara benar, tunjuk arah pusing, bergetar menghadap Kaabah
• Tengah malam Islam, sepertiga malam terakhir dan kaedah pengira waktu anda
• Jadual bulan ini dan depan, PDF sehari, seminggu, sebulan atau Ramadan

PERINGATAN DAN AZAN

• Tiap solat: tiada, pemberitahuan atau penggera cukup kuat untuk Subuh, walau aplikasi ditutup. Boleh bunyi ketika senyap
• Azan Sunni dan Syiah, atau sebarang bunyi telefon
• Peringatan lembut 5 hingga 30 minit sebelum solat, pemberitahuan senyap solat seterusnya
• Loceng di tiap solat: hidup atau matikan peringatan
• Semakan peringatan: apa yang disekat telefon anda, dengan butang pembetulan

SOLAT SAYA

• Peribadi: tanda setiap solat, lihat minggu dalam bulatan, 30 hari dalam kalendar
• Ia merekod, tak pernah menghakimi. Rentetan hari pilihan, Jeda, pindah ke telefon baharu
• Puasa ganti: satu kiraan, berkurang tiap kali diganti

RAMADAN DAN HARI RAYA

• Sahur dan berbuka, kiraan detik, tempoh puasa, jadual Ramadan dan ucapan Aidilfitri dan Aidiladha
• Peringatan sahur 15 hingga 60 minit sebelum tamatnya, hidup secara lalai dalam Ramadan
• Peringatan pilihan malam sebelum puasa sunat: Isnin, Khamis, Ayyamul Bidh, Asyura, Arafah, Syawal

WIDGET DAN WEAR OS

• Tiga widget: kiraan detik, waktu hari ini dan lima waktu sebaris
• Aplikasi, tile dan kiblat Wear OS, ikut telefon atau berdiri sendiri

UNTUK SEMUA

• Bahasa aplikasi: Inggeris, Arab, Urdu, Bengali, Turki, Indonesia (tiada Melayu), pilih di aplikasi atau ikut telefon
• Tema cerah dan gelap, teks besar dan pembaca skrin

MAZHAB ANDA, MASJID ANDA

• Sunni: Hanafi, Syafie, Maliki dan Hanbali, tiap satu dengan kaedah Asar
• Syiah: Jafari / Ithna Asyari, dengan kaedah Maghrib yang betul
• 13 kaedah pengiraan: Muslim World League, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Kemenag/MUIS, Diyanet, Moonsighting Committee, Jafari dan Tehran
• Waktu berjemaah (iqamah) dan Jumaat masjid anda
• Ikut masjid anda: alih solat hingga 30 minit, salin papan masjid, atau anjak tarikh Hijrah sehari dua

PRIVASI ANDA

• Tiada pembelian, akaun, log masuk
• Kiraan penggunaan pilihan, mati kecuali anda setuju. Tiada laporan ranap
• Lokasi anggaran, dibaca semasa aplikasi dibuka, atau taip nama bandar. Koordinat anda tidak pernah dihantar kepada pembangun atau kiraan penggunaan
• Nama bandar dari perkhidmatan tempat telefon, biasanya Google. Bandar ditaip dicari dalam talian di situ atau oleh Open-Meteo

JUJUR TENTANG APA ADANYA

SajdaTime ialah pembantu, bukan pihak berkuasa agama. Waktu ini dikira oleh telefon anda dari kedudukan matahari dengan kaedah pengiraan yang diterbitkan, dan tidak dibekalkan oleh sebarang masjid, ulama atau pihak berkuasa. Aplikasi ini ditulis oleh seorang individu dengan bantuan kecerdasan buatan, dan boleh tersilap. Jika SajdaTime dan masjid anda berbeza, ikutlah masjid anda. Jika sesuatu waktu atau arah nampak tidak kena, atau anda tidak pasti, sila tanya mereka atau orang lain yang layak menasihati anda.

Waktu solat dikira dengan adhan-java oleh Batoul Apps, pustaka sumber terbuka yang meluas digunakan, dan disemak dengan jadual rujukan bebas sebelum setiap keluaran. Namun, aplikasi ini diberi percuma dan seadanya, tanpa waranti dan tanpa janji ketepatan, jadi jika ketepatan penting bagi anda, sila jangan hanya bergantung padanya.

PERCUMA, DAN KEKAL PERCUMA

Tiada versi berbayar, tiada langganan dan tiada yang dikunci. SajdaTime diberi percuma sebagai sedekah jariah untuk ummah.

Saya hanya minta satu perkara sebagai balasan: sudilah doakan saya, keluarga saya dan ibu bapa saya. Jazakallahu khairan.
```

**What's new** `494 / 500` (2 Nov 2026, rewritten to the approved English; was 494)
```
Waktu malam: tengah malam Islam dan sepertiga malam terakhir. Semakan peringatan: apa yang disekat telefon. Peringatan pilihan sebelum puasa sunat. Solat saya: rekod solat peribadi, di telefon. Loceng pada setiap solat: hidupkan atau matikan peringatannya. Jadual dengan simpan PDF. Tambah waktu berjemaah dan Jumaat masjid anda. Tarikh Hijrah membuka tarikh Islam setahun. Kiblat memberitahu arah pusing. Widget baris lima waktu. Kini dalam Bengali. Jika masjid anda berbeza, ikut masjid anda.
```

### Bengali (bn-BD), 1.6.0

Search phrases this listing targets: নামাজের সময়সূচি · নামাজের সময় · কিবলা কম্পাস · আজান · নামাজ ট্র্যাকার

**Title** `27 / 30` (unchanged from 1.5.0)
```
SajdaTime: নামাজের সময়সূচি
```

**Short description** `76 / 80`. Adds "ব্যক্তিগত নামাজ ট্র্যাকার" (personal namaz tracker). Drops "সুন্নি ও শিয়া", as the English did.
```
অফলাইন নামাজের সময়, আজান, কিবলা কম্পাস ও ব্যক্তিগত নামাজ ট্র্যাকার, Wear OS
```

**Full description** `3996 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3983)
```
SajdaTime সুন্নি ও শিয়া মুসলমানদের জন্য নামাজের (সালাত) সময়সূচি, আজানের অ্যালার্ট, কিবলা কম্পাস ও ব্যক্তিগত নামাজ ট্র্যাকার নিয়ে আসে, আপনার ফোন ও Wear OS ঘড়িতে।
সময় আপনার ফোনেই হিসাব হয়, অফলাইনে, নেটওয়ার্ক না থাকলেও চলে। কোনো বিজ্ঞাপন নেই, অ্যাকাউন্ট লাগে না।

নামাজের সময় ও কিবলা

• ফজর, সূর্যোদয়, যোহর, আসর, মাগরিব ও এশা, লাইভ কাউন্টডাউন আর বদলানো আকাশ
• হিজরি তারিখ (ইসলামি ক্যালেন্ডার) ও বছরের ইসলামি তারিখ, শিয়া তারিখসহ
• কিবলার দিক: প্রকৃত উত্তর অনুযায়ী কম্পাস, কোন দিকে ঘুরবেন বলে, কাবার দিকে মুখ করলে ভাইব্রেট করে
• ইসলামি মধ্যরাত, রাতের শেষ তৃতীয়াংশ, ও কোন পদ্ধতিতে আপনার সময় হিসাব হয়েছে
• এই মাস ও পরের মাসের সময়সূচি, ও একদিন, এক সপ্তাহ, পুরো মাস বা রমজানের PDF

অ্যালার্ট ও আজান

• প্রতি ওয়াক্তে: কিছুই না, নোটিফিকেশন, অথবা ফজরের জন্য যথেষ্ট জোরালো অ্যালার্ম, অ্যাপ বন্ধ থাকলেও। চাইলে সাইলেন্টেও বাজবে
• সুন্নি ও শিয়াদের জন্য আজান (আযান), অথবা ফোনের যেকোনো শব্দ
• নামাজের ৫ থেকে ৩০ মিনিট আগে শান্ত রিমাইন্ডার, আর পরের নামাজের নীরব নোটিফিকেশন
• প্রতিটি নামাজে একটি ঘণ্টা, তার অ্যালার্ট চালু বা বন্ধ করতে
• অ্যালার্ট পরীক্ষা: ফোন কী আটকে দিচ্ছে, ঠিক করার বোতামসহ

আমার নামাজ

• ব্যক্তিগত: প্রতিটি নামাজে টিক দিন, সপ্তাহ রিংয়ে আর ৩০ দিন ক্যালেন্ডারে দেখুন
• এটি শুধু রেকর্ড রাখে, কখনও বিচার করে না। ঐচ্ছিক টানা দিন, বিরতি, আর নতুন ফোনে নেওয়া
• যে রোজাগুলো পূরণ করবেন: একটি সংখ্যা, প্রতিবার পূরণ করলে এক কমে

রমজান ও ঈদ

• সাহরি (সেহরি) ও ইফতারের সময়, কাউন্টডাউন, রোজা কতক্ষণের, রমজানের সময়সূচি, আর ঈদুল ফিতর ও ঈদুল আজহায় শুভেচ্ছা
• সাহরি শেষের ১৫ থেকে ৬০ মিনিট আগে রিমাইন্ডার, রমজানে ডিফল্ট হিসেবে চালু
• সুন্নত রোজার আগের সন্ধ্যায় ঐচ্ছিক রিমাইন্ডার: সোমবার, বৃহস্পতিবার, আইয়ামে বীজ, আশুরা, আরাফা, শাওয়াল

উইজেট ও Wear OS

• তিনটি উইজেট: কাউন্টডাউন, আজকের সময়, আর এক সারিতে পাঁচ ওয়াক্ত
• Wear OS অ্যাপ, টাইল ও কিবলা, ফোন মেনে বা নিজে নিজে চলে

সবার জন্য

• বাংলা, ইংরেজি, আরবি, উর্দু, তুর্কি ও ইন্দোনেশীয় ভাষায়। ভাষা অ্যাপে বেছে নিন বা ফোন অনুযায়ী
• লাইট ও ডার্ক থিম, বড় লেখা ও স্ক্রিন রিডার

আপনার মাযহাব, আপনার মসজিদ

• সুন্নি: হানাফি, শাফেয়ি, মালেকি ও হাম্বলি, প্রতিটির জন্য আসরের নিয়ম
• শিয়া: জাফরি / ইসনা আশারি, মাগরিবের সঠিক নিয়মসহ
• ১৩টি গণনা পদ্ধতি: মুসলিম ওয়ার্ল্ড লীগ, ISNA, উম্মুল কুরা, মিশরীয়, করাচি, দুবাই, কুয়েত, কাতার, Kemenag/MUIS, দিয়ানেত, মুনসাইটিং কমিটি, জাফরি ও তেহরান
• আপনার মসজিদের জামাত (ইকামত) ও জুমার সময়
• মসজিদের শুরুর সময়ের সাথে মেলান: কোনো নামাজ ৩০ মিনিট পর্যন্ত সরান বা বোর্ডের সময় নিন, অথবা ইসলামি তারিখ এক বা দুই দিন সরান

আপনার গোপনীয়তা

• কেনার কিছু নেই, কোনো অ্যাকাউন্ট বা সাইন ইন নেই
• ঐচ্ছিক ব্যবহারের গণনা, রাজি না হলে বন্ধ থাকে। কোনো ক্র্যাশ রিপোর্টিং নেই
• আনুমানিক অবস্থান, অ্যাপ খোলা থাকার সময় পড়া হয়, অথবা শহরের নাম লিখুন। আপনার স্থানাঙ্ক কখনও ডেভেলপারের কাছে বা ব্যবহারের গণনায় যায় না
• শহরের নাম আসে ফোনের নিজস্ব স্থান সেবা থেকে, সাধারণত Google। আপনার লেখা শহর সেখানেই অনলাইনে খোঁজা হয়, অথবা Open-Meteo দিয়ে

এটি আসলে কী, সৎভাবে বলি

SajdaTime একটি সহায়ক, কোনো ধর্মীয় কর্তৃপক্ষ নয়। আপনার ফোন প্রকাশিত গণনা পদ্ধতি অনুযায়ী সূর্যের অবস্থান থেকে এই সময়গুলো হিসাব করে। এগুলো কোনো মসজিদ, আলেম বা কর্তৃপক্ষের দেওয়া নয়। অ্যাপটি একজন ব্যক্তি লিখেছেন, কৃত্রিম বুদ্ধিমত্তার সাহায্য নিয়ে, এবং এতে ভুল হতে পারে। SajdaTime আর আপনার মসজিদের মধ্যে অমিল হলে আপনার মসজিদকেই অনুসরণ করুন। কোনো সময় বা দিক কখনও ঠিক মনে না হলে, বা আপনি নিশ্চিত না হলে, অনুগ্রহ করে মসজিদে অথবা পরামর্শ দেওয়ার যোগ্য অন্য কাউকে জিজ্ঞেস করুন।

নামাজের সময় হিসাব করা হয় Batoul Apps নির্মিত adhan-java দিয়ে, যা বহুল ব্যবহৃত একটি ওপেন সোর্স লাইব্রেরি, এবং প্রতিটি রিলিজের আগে স্বতন্ত্র রেফারেন্স সময়সূচির সঙ্গে মিলিয়ে দেখা হয়। তবুও অ্যাপটি বিনামূল্যে এবং যেমন আছে তেমনভাবে দেওয়া হয়, কোনো ওয়ারেন্টি বা নির্ভুলতার প্রতিশ্রুতি ছাড়া, তাই আপনার কাছে যেখানে নির্ভুল হওয়া গুরুত্বপূর্ণ, সেখানে অনুগ্রহ করে শুধু এর ওপর নির্ভর করবেন না।

বিনামূল্যে, এবং বিনামূল্যেই থাকবে

কোনো পেইড সংস্করণ নেই, সাবস্ক্রিপশন নেই, কিছুই তালাবদ্ধ নেই। SajdaTime উম্মাহর জন্য সদকায়ে জারিয়া হিসেবে বিনামূল্যে দেওয়া হয়েছে।

বিনিময়ে আমার একটাই অনুরোধ: অনুগ্রহ করে আপনার দোয়ায় আমাকে, আমার পরিবারকে ও আমার মা বাবাকে রাখবেন। জাযাকাল্লাহু খাইরান।
```

**What's new** `497 / 500` (2 Nov 2026, rewritten to the approved English; was 490)
```
অ্যাপ এখন বাংলায়। রাতের সময়: ইসলামি মধ্যরাত ও রাতের শেষ তৃতীয়াংশ। অ্যালার্ট পরীক্ষা: আপনার ফোন কী আটকে দিচ্ছে তা দেখুন। সুন্নত রোজার আগে ঐচ্ছিক রিমাইন্ডার। আমার নামাজ: আপনার নামাজের ব্যক্তিগত রেকর্ড, ফোনেই রাখা। প্রতিটি নামাজের ঘণ্টা তার অ্যালার্ট চালু বা বন্ধ করে। সময়সূচি, PDF সেভের সুবিধাসহ। আপনার মসজিদের জামাত ও জুমার সময় যোগ করুন। হিজরি তারিখ খুললে বছরের ইসলামি তারিখগুলো দেখা যায়। কিবলা বলে দেয় কোন দিকে ঘুরবেন। পাঁচ ওয়াক্তের উইজেট সারি। মসজিদের সঙ্গে অমিল হলে মসজিদকেই অনুসরণ করুন।
```

### French (fr-FR), 1.6.0

Search phrases this listing targets: horaires de prière · heures de prière · heure de prière · qibla · adhan · azan · application prière islam sans pub · suivi des prières

**Title** `29 / 30` (unchanged from 1.5.0)
```
SajdaTime: Horaires de prière
```

**Short description** `77 / 80`. Adds "suivi privé des prières" (private prayer tracking). Drops "sunnites et chiites", as the English did.
```
Heures de prière hors ligne, adhan, Qibla et suivi privé des prières. Wear OS
```

**Full description** `3998 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3992)
```
SajdaTime : horaires de prière (salat), alertes d'adhan, boussole Qibla et suivi privé des prières, pour sunnites et chiites, sur téléphone et montre Wear OS.
Calculés sur le téléphone, sans réseau. Ni pub ni compte.

HORAIRES ET QIBLA

• Fajr, lever du soleil, Dhuhr, Asr, Maghrib et Isha, compte à rebours en direct, ciel changeant
• Date hégirienne et dates islamiques de l'année, dont chiites
• Qibla : boussole au nord vrai qui dit où tourner, vibre face à la Kaaba
• Minuit islamique, dernier tiers de la nuit, méthode de calcul utilisée
• Horaires du mois et du suivant, PDF d'un jour, semaine, mois ou Ramadan

ALERTES ET ADHAN

• Par prière : rien, notification ou alarme assez forte pour le Fajr, même l'appli fermée. Sonne en silencieux au choix
• Adhan (azan) sunnite et chiite, ou tout son du téléphone
• Rappel discret 5 à 30 min avant une prière, notification silencieuse de la suivante
• Une cloche par prière active ou coupe son alerte
• Contrôle des alertes : ce que bloque le téléphone, bouton pour corriger

MES PRIÈRES

• Privé : cochez chaque prière. Semaine en anneaux, 30 jours en calendrier
• Un relevé, pas un jugement. Série facultative, Pause, passage à un nouveau téléphone
• Jeûnes à rattraper : un compteur qui baisse à chaque rattrapage

RAMADAN ET AÏD

• Suhoor et iftar, compte à rebours, durée du jeûne, tableau du Ramadan, vœux pour l'Aïd al-Fitr et l'Aïd al-Adha
• Rappel du suhoor 15 à 60 min avant la fin, actif par défaut au Ramadan
• Rappels facultatifs le soir avant un jeûne sunna : lundi, jeudi, jours blancs, Achoura, Arafat, Chawwal

WIDGETS ET WEAR OS

• Trois widgets : compte à rebours, horaires du jour, cinq prières sur une ligne
• Appli, tuile et Qibla Wear OS, avec ou sans téléphone

POUR TOUS

• Appli en anglais, arabe, ourdou, bengali, turc, indonésien (sans français), au choix ou selon le téléphone
• Thèmes clair et sombre, grand texte, lecteurs d'écran

VOTRE ÉCOLE, VOTRE MOSQUÉE

• Sunnite : hanafite, chaféite, malikite, hanbalite, chacune sa règle d'Asr
• Chiite : jafarite / duodécimain, bonne règle du Maghrib
• 13 méthodes : Ligue islamique mondiale, ISNA, Umm al Qura, Égypte, Karachi, Dubaï, Koweït, Qatar, Kemenag/MUIS, Diyanet, Moonsighting Committee, Jafari et Téhéran
• Jama'ah (iqama) et Joumou'a de votre mosquée
• Suivre votre mosquée : décalez une prière (30 min max) ou la date hégirienne (1 ou 2 jours), ou copiez son affichage

VOTRE VIE PRIVÉE

• Rien à acheter, ni compte ni connexion
• Compteurs d'usage facultatifs, inactifs sans votre accord. Aucun rapport de plantage
• Position approximative, lue l'appli ouverte, ou saisissez votre ville. Vos coordonnées ne vont jamais au développeur ni aux compteurs
• Nom de la ville : service de localisation du téléphone, en général Google. Une ville saisie y est cherchée en ligne, ou par Open-Meteo

EN TOUTE HONNÊTETÉ

SajdaTime est une aide, pas une autorité religieuse. Votre téléphone calcule ces heures d'après la position du soleil, selon des méthodes publiées ; aucune mosquée, aucun savant ni aucune autorité ne les fournit. L'appli a été écrite par une seule personne, aidée de l'intelligence artificielle, et peut se tromper. Si SajdaTime et votre mosquée diffèrent, suivez votre mosquée. Si une heure ou une direction vous semble fausse, ou en cas de doute, merci de demander à votre mosquée ou à une autre personne qualifiée pour vous conseiller.

Les heures sont calculées avec adhan-java de Batoul Apps, bibliothèque open source très utilisée, et comparées avant chaque version à des calendriers de référence indépendants. Malgré tout, l'appli est offerte gratuitement et telle quelle, sans garantie ni promesse d'exactitude : si l'exactitude compte pour vous, merci de ne pas vous fier à elle seule.

GRATUIT, ET ÇA LE RESTERA

Ni version payante, ni abonnement, rien de verrouillé. SajdaTime est offert en sadaqa jariya pour la Oumma.

Je ne demande qu'une chose en retour : pensez à moi, à ma famille et à mes parents dans vos douas. Jazak Allah khayr.
```

**What's new** `499 / 500` (2 Nov 2026, rewritten to the approved English; was 500)
```
Nuit : minuit islamique et dernier tiers de la nuit. Contrôle des alertes : ce que bloque votre téléphone. Rappels facultatifs avant les jeûnes sunna. Mes prières : suivi privé, sur le téléphone. Une cloche par prière active ou coupe son alerte. Calendrier, enregistrable en PDF. Ajoutez jama'ah et Joumou'a de votre mosquée. La date hégirienne ouvre les dates islamiques de l'année. La Qibla dit où tourner. Widget des cinq prières. Aussi en bengali. Si votre mosquée diffère, suivez votre mosquée.
```

### Hindi (hi-IN), 1.6.0

Search phrases this listing targets: नमाज़ का समय · नमाज का टाइम · किबला · अज़ान · नमाज का टाइम टेबल · नमाज़ ट्रैकर

**Title** `23 / 30` (unchanged from 1.5.0)
```
SajdaTime: नमाज़ का समय
```

**Short description** `80 / 80`. Adds "निजी नमाज़ ट्रैकर" (private namaz tracker). Keeps Sunni and Shia, which still fit.
```
ऑफ़लाइन नमाज़ का समय, अज़ान, किबला और निजी नमाज़ ट्रैकर, सुन्नी और शिया, Wear OS
```

**Full description** `3980 / 4000` (2 Nov 2026, rebuilt from the English Ali approved that day, see the note at the top of this section; was 3990)
```
SajdaTime आपको नमाज़ (सलात) का समय, अज़ान अलर्ट, क़िबला कम्पास और निजी नमाज़ ट्रैकर देता है, सुन्नी और शिया मुसलमानों के लिए, आपके फ़ोन और Wear OS घड़ी पर।
समय फ़ोन पर ही निकलता है, सिग्नल की ज़रूरत नहीं। कोई विज्ञापन नहीं, कोई खाता नहीं।

नमाज़ का समय और क़िबला

• फ़ज्र, सूर्योदय, ज़ुहर, अस्र, मग़रिब और इशा, लाइव काउंटडाउन और बदलता आसमान
• हिजरी तारीख़ (इस्लामी कैलेंडर) और साल की इस्लामी तारीख़ें, शिया तारीख़ें भी
• क़िबला: असली उत्तर वाला कम्पास, जो बताता है किस तरफ़ मुड़ें और काबा की ओर मुँह होते ही वाइब्रेट करता है
• इस्लामी आधी रात, रात की आख़िरी तिहाई, और किस तरीक़े से आपके समय निकले
• इस और अगले महीने का टाइम टेबल, और एक दिन, एक हफ़्ते, महीने या रमज़ान का PDF

अलर्ट और अज़ान

• हर नमाज़ के लिए: कुछ नहीं, नोटिफ़िकेशन, या फ़ज्र के लिए काफ़ी तेज़ अलार्म, ऐप बंद होने पर भी। चाहें तो साइलेंट पर भी बजे
• सुन्नी और शिया दोनों के लिए अज़ान (azan), या फ़ोन की कोई भी आवाज़
• नमाज़ से 5 से 30 मिनट पहले हल्का रिमाइंडर, और अगली नमाज़ का साइलेंट नोटिफ़िकेशन
• हर नमाज़ पर एक घंटी, उसका अलर्ट चालू या बंद करने के लिए
• अलर्ट जाँच: आपका फ़ोन क्या रोक रहा है, ठीक करने के बटन के साथ

मेरी नमाज़ें

• निजी: हर नमाज़ पर टिक करें, हफ़्ता छल्लों में और 30 दिन कैलेंडर में देखें
• यह बस दर्ज करता है, कभी परखता नहीं। वैकल्पिक स्ट्रीक, पॉज़, और नए फ़ोन पर ले जाना
• बाक़ी रोज़े: एक ही गिनती, हर बाक़ी रोज़ा रखने पर एक कम

रमज़ान और ईद

• सहरी और इफ़्तार का समय, काउंटडाउन, रोज़े की अवधि, रमज़ान टाइम टेबल, और ईद उल फ़ित्र व ईद उल अज़हा पर मुबारकबाद
• सहरी ख़त्म होने से 15 से 60 मिनट पहले रिमाइंडर, रमज़ान में पहले से चालू
• सुन्नत रोज़े से एक शाम पहले वैकल्पिक रिमाइंडर: सोमवार, गुरुवार, अय्याम ए बीज़, आशूरा, अरफ़ा, शव्वाल

विजेट और Wear OS

• तीन विजेट: काउंटडाउन, आज के समय, और एक पंक्ति में पाँचों नमाज़ें
• Wear OS ऐप, टाइल और क़िबला, फ़ोन के अनुसार या अपने आप

सबके लिए

• ऐप ख़ुद अंग्रेज़ी, अरबी, उर्दू, बांग्ला, तुर्की और इंडोनेशियाई में है, हिंदी में नहीं। भाषा ऐप में चुनें या फ़ोन के हिसाब से
• लाइट और डार्क थीम, बड़े अक्षर और स्क्रीन रीडर

आपका मसलक, आपकी मस्जिद

• सुन्नी: हनफ़ी, शाफ़ई, मालिकी और हंबली, हर एक के लिए अस्र का नियम
• शिया: जाफ़री / इसना अशरी, मग़रिब के सही नियम के साथ
• हिसाब के 13 तरीक़े: मुस्लिम वर्ल्ड लीग, ISNA, उम्म अल क़ुरा, मिस्र, कराची, दुबई, कुवैत, क़तर, Kemenag/MUIS, दियानत, मूनसाइटिंग कमेटी, जाफ़री और तेहरान
• आपकी मस्जिद की जमाअत (इक़ामत) और जुमा का समय
• अपनी मस्जिद से मिलाएँ: कोई नमाज़ 30 मिनट तक आगे पीछे करें या बोर्ड से समय लें, या इस्लामी तारीख़ एक या दो दिन आगे पीछे करें

आपकी निजता

• ख़रीदने को कुछ नहीं, न खाता, न साइन इन
• वैकल्पिक उपयोग आँकड़े, आपकी हाँ के बिना बंद। कोई क्रैश रिपोर्टिंग नहीं
• अनुमानित लोकेशन, ऐप खुला होने पर ही पढ़ी जाती है, या उसकी जगह शहर का नाम लिखें। आपके कोऑर्डिनेट्स कभी डेवलपर तक या उपयोग आँकड़ों में नहीं जाते
• शहर का नाम फ़ोन की अपनी जगह खोजने वाली सेवा से आता है, आम तौर पर Google। लिखा गया शहर वहीं ऑनलाइन ढूँढा जाता है, या Open-Meteo से

यह क्या है, ईमानदारी से

SajdaTime एक मददगार है, कोई दीनी अथॉरिटी नहीं। आपका फ़ोन ये समय सूरज की स्थिति से, प्रकाशित गणना विधियों के ज़रिए निकालता है। ये किसी मस्जिद, आलिम या अथॉरिटी की ओर से नहीं दिए जाते। यह ऐप एक व्यक्ति ने आर्टिफ़िशियल इंटेलिजेंस की मदद से लिखा है, और इससे ग़लती हो सकती है। जहाँ SajdaTime और आपकी मस्जिद में अंतर हो, वहाँ अपनी मस्जिद के अनुसार चलें। अगर कभी कोई समय या दिशा ठीक न लगे, या आपको यक़ीन न हो, तो कृपया अपनी मस्जिद से या सलाह देने के योग्य किसी और व्यक्ति से पूछ लें।

नमाज़ के समय Batoul Apps की adhan-java से निकाले जाते हैं, जो बहुत इस्तेमाल होने वाली एक ओपन सोर्स लाइब्रेरी है, और हर रिलीज़ से पहले स्वतंत्र संदर्भ टाइम टेबल से मिलाकर जाँचे जाते हैं। फिर भी यह ऐप मुफ़्त और जैसा है वैसा ही दिया गया है, बिना किसी वारंटी और बिना सटीकता के किसी वादे के, इसलिए जहाँ बिल्कुल सही होना आपके लिए मायने रखता है, वहाँ कृपया सिर्फ़ इसी पर भरोसा न करें।

मुफ़्त, और मुफ़्त ही रहेगा

न पेड वर्ज़न, न सब्सक्रिप्शन, और कुछ भी लॉक नहीं। SajdaTime उम्मत के लिए सदक़ा जारिया के तौर पर मुफ़्त दिया गया है।

बदले में मैं बस एक ही चीज़ माँगता हूँ: कृपया मुझे, मेरे परिवार को और मेरे माँ बाप को अपनी दुआओं में याद रखें। जज़ाकल्लाह ख़ैर।
```

**What's new** `499 / 500` (2 Nov 2026, rewritten to the approved English; was 499)
```
रात के समय: इस्लामी आधी रात और रात की आख़िरी तिहाई। अलर्ट जाँच: देखें फ़ोन क्या रोक रहा है। सुन्नत रोज़ों से पहले वैकल्पिक रिमाइंडर। मेरी नमाज़ें: नमाज़ों का निजी रिकॉर्ड, फ़ोन पर ही। हर नमाज़ की घंटी उसका अलर्ट चालू या बंद करती है। टाइम टेबल, PDF सेव के साथ। अपनी मस्जिद की जमाअत और जुमा का समय जोड़ें। हिजरी तारीख़ से साल की इस्लामी तारीख़ें खुलती हैं। क़िबला बताता है कि किस तरफ़ मुड़ें। पाँच नमाज़ों की विजेट पट्टी। ऐप अब बांग्ला में भी। जहाँ आपकी मस्जिद में अंतर हो, अपनी मस्जिद के अनुसार चलें।
```

---

## 1.7.0 watch note, approved by Ali 6 Nov 2026 (Wear OS What's new, paste on release day)

English (approved): `The watch is now in Bengali and marks the prayer that is current, like the phone.` The five translations below, all well under Play's 500 limit; the English is in `LISTING.md`.

### Arabic (ar), 1.7.0 watch note

**Watch What's new**
```
ساعة Wear OS الآن بالبنغالية، وتُميّز الصلاة الحالية مثل الهاتف.
```

### Urdu (ur), 1.7.0 watch note

**Watch What's new**
```
گھڑی اب بنگالی میں ہے اور موجودہ نماز کو نشان زد کرتی ہے، بالکل فون کی طرح۔
```

### Turkish (tr-TR), 1.7.0 watch note

**Watch What's new**
```
Saat artık Bengalce ve telefon gibi şu anki namazı işaretliyor.
```

### Indonesian (id-ID), 1.7.0 watch note

**Watch What's new**
```
Jam tangan kini tersedia dalam bahasa Bengali dan menandai salat saat ini, seperti di ponsel.
```

### Bengali (bn-BD), 1.7.0 watch note

**Watch What's new**
```
ঘড়ি এখন বাংলায় পাওয়া যায় এবং ফোনের মতোই বর্তমান নামাজ চিহ্নিত করে।
```

## 1.5.0 listings, FINAL 19 Oct 2026, full descriptions rebuilt 21 Oct 2026 from the regrouped English (live since 23 Oct 2026, superseded by 1.6.0 on its release day)

**23 Oct 2026, every full description:** the Wear line now names the watch's Qibla, Arabic and Bengali also name the 15 to 60
minute suhoor setting, and a "coming soon to Chrome and Edge" line follows the Wear line (the owner: "we are going to be on
chrome and edge very soon"; the extension is designed, not built). To fit 4000, seven languages dropped their "the method is
set for your school and can be changed" line (Arabic had room and kept it). Measured by Python `len` after the change:
ar 3525, ur 3961, tr 3974, id 3980, ms 3979, bn 3965, fr 3982, hi 3978 (after the review's Arabic, Indonesian and Malay wording fixes). Change or remove the Chrome and Edge line in the same
edit as the English one (LISTING.md says when).

**Rebuilt 21 Oct 2026 from the regrouped English.** The English full description was regrouped on 21 Oct 2026 (five feature
headings, new bullets for the silent next prayer notification, Play on silent, the Eid greeting and the widgets' town and theme,
the suhoor reminder now on by default an hour before suhoor ends, the Ramadan timetable folded into the PDF bullet, the
"most free prayer apps" paragraph and the bracket after the method line removed, several lines shortened). Every full
description below was rebuilt from it the same day, keeping each language's existing wording wherever the meaning did not
change, and the HONEST and FREE sections untouched (checked with `git diff`: no line of either changed in any language).
Translated by Claude, then back translated line by line against the English by the same session. Titles and short descriptions
are unchanged. Indonesian, Malay and French still leave out the far north bullet for length. The counts are Python `len`, newlines
counted, measured after the rebuild.

Rebuilt on 19 Oct 2026 from the 1.5.0 English listing (`LISTING.md`, "1.5.0 listing, FINAL"), at the owner's request to
name every feature and use the words each market searches for. Translated by Claude (the owner's rule of 9 Oct 2026, no
native speaker review), each language then **reviewed independently** by a separate agent that back translated it first and
compared it with the English sentence by sentence: no meaning error, no softened disclaimer and no policy breach was found;
their wording fixes were applied (for example the Indonesian and Malay "do not rely on it alone", the Bengali "loud enough
for Fajr", the Arabic "اتجاه القبلة" search phrase, French grammar). The back translations, the translators' notes and the
review outcome are in `docs/translation/store-listing-1.5.0.md` (the back translations predate those small fixes).

Rules every block keeps: no price or promotion word in a title or short description (the Console flags them; "free" and "no
ads" stay in the full descriptions as facts); "Wear OS" in Latin in every full description; all four disclaimer points
unsoftened; the dua in the first person; the location claim as CLAUDE.md requires. Every count is Python `len` of the block,
newlines counted, which matches Play's counter for these scripts. Malay, Bengali, French and Hindi say plainly that the app
itself is in English, Arabic, Urdu, Turkish and Indonesian. Indonesian, Malay and French leave out the far north bullet for
length (4000 is Play's hard limit). **The 1.4.0 era drafts further down are superseded by this section.**

How to add them: Play Console, Grow users, Store presence, Store listings, Manage translations, Add your own translations;
pick the language, paste title, short and full description, save. The screenshots and feature graphic are shared.

### Arabic (ar), 1.5.0

Search phrases this listing targets: مواقيت الصلاة · اوقات الصلاة · اتجاه القبلة · تطبيق مواقيت الصلاة بدون نت

**Title** `30 / 30`
```
SajdaTime: مواقيت الصلاة، قبلة
```

**Short description** `64 / 80`
```
أوقات الصلاة والأذان والقبلة بدون نت، للسنة والشيعة، مع Wear OS.
```

**Full description** `3525 / 4000` (23 Oct 2026; was 3472)
```
يمنحك SajdaTime مواقيت الصلاة وتنبيهات الأذان وبوصلة تحدد اتجاه القبلة، للمسلمين من السنة والشيعة، على هاتف أندرويد وساعة Wear OS. بلا إعلانات، وبلا حساب، وتعمل مواقيت الصلاة بدون إنترنت.

تُحسب مواقيت الصلوات الخمس على هاتفك نفسه، فتعمل حتى حيث لا توجد تغطية إطلاقًا.

مواقيت الصلاة والقبلة

• الفجر والشروق والظهر والعصر والمغرب والعشاء أينما كنت، مع عدّ تنازلي مباشر حتى الصلاة التالية
• التاريخ الهجري (التقويم الإسلامي) بجانب تاريخ اليوم
• اتجاه القبلة: بوصلة مصحّحة إلى الشمال الحقيقي، تهتز مرة واحدة حين تتجه نحو الكعبة
• جداول مواقيت بصيغة PDF للحفظ أو الطباعة: لليوم، أو 7 أيام، أو الشهر، أو رمضان

التنبيهات والأذان

• لكل صلاة: إيقاف، أو إشعار، أو منبّه عالٍ بما يكفي لصلاة الفجر، حتى والتطبيق مغلق
• أذان مدمج للسنة وللشيعة، أو أي صوت على هاتفك
• تذكير اختياري قبل الصلوات التي تختارها، من 5 إلى 30 دقيقة
• إشعار صامت يعرض الصلاة التالية والعدّ التنازلي إليها
• التشغيل في الوضع الصامت: اسمح للمنبّه بأن يرنّ حتى وهاتفك على الوضع الصامت

رمضان والعيد

• وقتا السحور والإفطار لموقعك، وعدّ تنازلي، ومدة صيام كل يوم
• تذكير بالسحور قبل انتهاء وقته بـ 15 إلى 60 دقيقة، مفعّل ما لم توقفه
• تهنئة بالعيد في عيد الفطر وعيد الأضحى

التطبيقات المصغّرة وساعة Wear OS

• تطبيقات مصغّرة للشاشة الرئيسية: عدّ تنازلي كبير حتى الصلاة التالية ومواقيت اليوم، مع اسم بلدتك، وبمظهر التطبيق نفسه
• تطبيق Wear OS مع بطاقة وبوصلة قبلة، يتبع هاتفك أو يعمل وحده
• قريبًا على متصفحي Chrome وEdge

للجميع

• الإنجليزية والعربية والأردية والتركية والإندونيسية، تختار اللغة في التطبيق أو يتبع لغة هاتفك
• مظهر فاتح وآخر داكن. ويعمل مع الخط الكبير وقارئات الشاشة

مصمَّم وفق مذهبك

• السنة: الحنفي والشافعي والمالكي والحنبلي، مع قاعدة العصر الصحيحة لكل منها
• الشيعة: الجعفري / الاثنا عشري، بما في ذلك قاعدة المغرب الصحيحة
• 13 طريقة حساب: رابطة العالم الإسلامي، ISNA، أم القرى، الهيئة المصرية، كراتشي، دبي، الكويت، قطر، Kemenag/MUIS (إندونيسيا وسنغافورة)، ديانت (تركيا)، لجنة رؤية الهلال، الجعفري وطهران
• تُختار الطريقة بحسب مذهبك، ويمكنك تغييرها
• «طابِق مسجدك»: اضبط أي صلاة على لوحة مسجدك في حدود 30 دقيقة، أو قدّم التاريخ الهجري أو أخّره يومًا أو يومين
• فجر وعشاء معقولان في أقصى الشمال صيفًا

خصوصيتك ليست هي الثمن

• لا إعلانات، ولا شيء تشتريه
• لا حسابات، ولا تسجيل دخول، ولا بريد إلكتروني
• إحصاءات استخدام اختيارية تتحكم بها من الإعدادات، وتبقى متوقفة ما لم توافق. ولا تقارير أعطال
• موقع تقريبي فقط، يُقرأ والتطبيق مفتوح. ولا تصل إحداثياتك أبدًا إلى المطوّر ولا إلى إحصاءات الاستخدام
• يُبحث عن اسم بلدتك عبر خدمة البحث عن الأماكن في هاتفك نفسه، وهي Google في الغالب. وتشرح سياسة الخصوصية ما يعنيه ذلك بالضبط
• النسخ الاحتياطي السحابي متوقف، فلا يُنسخ أي شيء إلى خادم

تفضّل ألا تشارك موقعك؟ اكتب اسم بلدتك بدلًا من ذلك. يُبحث عنه مرة واحدة عبر الإنترنت.

بصراحة: ما هو هذا التطبيق

تطبيق SajdaTime مساعد، وليس مرجعًا دينيًا. يحسب هاتفك هذه الأوقات من موقع الشمس باستخدام طرق حساب منشورة، ولا يقدّمها أي مسجد أو عالم أو جهة. التطبيق من عمل شخص واحد، بمساعدة الذكاء الاصطناعي، وقد يقع فيه الخطأ. وحيث يختلف SajdaTime ومسجدك، فاتبع مسجدك. وإن بدا لك يومًا وقت أو اتجاه غير صحيح، أو لم تكن متأكدًا، فالرجاء أن تسألهم أو تسأل شخصًا آخر مؤهلًا لينصحك.

تُحسب مواقيت الصلاة بمكتبة adhan-java من Batoul Apps، وهي مكتبة مفتوحة المصدر واسعة الاستخدام، وتُقارَن المواقيت بجداول مرجعية مستقلة قبل كل إصدار. ومع ذلك يُقدَّم التطبيق مجانًا وكما هو، دون أي ضمان ودون أي وعد بالدقة، فحيث تهمّك الدقة التامة، فالرجاء ألا تعتمد عليه وحده.

مجاني، وسيبقى مجانيًا

لا نسخة مدفوعة، ولا اشتراك، ولا شيء مقفل. يُقدَّم SajdaTime مجانًا صدقةً جاريةً للأمة.

لا أطلب في المقابل إلا شيئًا واحدًا: أرجو أن تذكرني وعائلتي ووالديّ في دعائك. جزاكم الله خيرًا.
```

### Urdu (ur), 1.5.0

Search phrases this listing targets: نماز کے اوقات · نماز کا وقت · قبلہ رخ · نماز کا وقت حنفی · اوقات نماز

**Title** `30 / 30`
```
SajdaTime: نماز کے اوقات، قبلہ
```

**Short description** `65 / 80`
```
سنی و شیعہ کے لیے آف لائن اوقات نماز، اذان، قبلہ اور Wear OS ایپ۔
```

**Full description** `3961 / 4000` (23 Oct 2026; was 3987)
```
آپ کے اینڈرائیڈ فون اور Wear OS گھڑی پر SajdaTime سنی اور شیعہ مسلمانوں کو نماز کے اوقات، اذان کے الرٹ اور قبلہ نما دیتی ہے۔ نہ اشتہارات، نہ اکاؤنٹ، اور نماز کے اوقات آف لائن کام کرتے ہیں۔

آپ نماز کہیں یا صلوٰۃ، اوقات آپ کے اپنے فون پر ہی نکالے جاتے ہیں، اس لیے سگنل بالکل نہ ہونے پر بھی کام کرتے ہیں۔

نماز کے اوقات اور قبلہ

• فجر، طلوع آفتاب، ظہر، عصر، مغرب اور عشاء، آپ جہاں بھی ہوں، اور اگلی نماز تک لمحہ بہ لمحہ الٹی گنتی
• آج کی تاریخ کے ساتھ ہجری تاریخ (اسلامی کیلنڈر)
• قبلہ رخ: اصل شمال کے مطابق درست قبلہ نما، جو کعبہ کی طرف رخ ہوتے ہی ایک بار وائبریٹ کرتا ہے
• محفوظ کرنے یا پرنٹ کرنے کے لیے PDF نظام الاوقات: آج، 7 دن، مہینہ یا رمضان

الرٹ اور اذان

• ہر نماز کے لیے: کچھ نہیں، اطلاع، یا فجر کے لیے کافی تیز الارم، چاہے ایپ بند ہو
• سنی اور شیعہ صارفین کے لیے ایپ میں شامل اذان، یا آپ کے فون کی کوئی بھی آواز
• آپ کی چنی ہوئی نمازوں سے 5 سے 30 منٹ پہلے اختیاری یاددہانی
• ایک خاموش اطلاع جس میں اگلی نماز اور اس تک کی الٹی گنتی ہو
• سائلنٹ پر بھی بجائیں: فون سائلنٹ ہونے پر بھی الارم بجنے دیں

رمضان اور عید

• آپ کے مقام کے لیے سحری اور افطار کے اوقات، الٹی گنتی، اور ہر روزے کا دورانیہ
• سحری ختم ہونے سے ایک گھنٹہ پہلے سحری کی یاددہانی، جو آن رہتی ہے جب تک آپ بند نہ کریں
• عید الفطر اور عید الاضحیٰ پر عید کی مبارکباد

ویجٹ اور Wear OS

• ہوم اسکرین ویجٹ: اگلی نماز تک بڑی الٹی گنتی اور آج کے اوقات، آپ کے شہر کے نام کے ساتھ، ایپ کے تھیم میں
• Wear OS ایپ، ٹائل اور قبلہ جو فون کے ساتھ یا بغیر چلتی ہیں
• جلد ہی Chrome اور Edge براؤزر پر بھی

سب کے لیے

• انگریزی، عربی، اردو، ترکی اور انڈونیشی، ایپ میں منتخب کریں یا فون کی زبان کے مطابق
• روشن اور گہرا تھیم۔ بڑے حروف اور اسکرین ریڈر کے ساتھ کام کرتی ہے

آپ کے مسلک کے مطابق

• سنی: حنفی، شافعی، مالکی اور حنبلی، ہر ایک کے لیے عصر کا درست اصول
• شیعہ: جعفری / اثنا عشری، مغرب کے درست اصول سمیت
• حساب کے 13 طریقے: مسلم ورلڈ لیگ، ISNA، ام القریٰ، مصری، کراچی، دبئی، کویت، قطر، Kemenag/MUIS (انڈونیشیا، سنگاپور)، دیانت (ترکی)، مون سائٹنگ کمیٹی، جعفری اور تہران
• «اپنی مسجد سے ملائیں»: کسی بھی نماز کو 30 منٹ کے اندر اپنی مسجد کے بورڈ کے مطابق کر لیں، یا اسلامی تاریخ ایک دو دن آگے پیچھے کریں
• دور شمال میں گرمیوں کے دوران فجر اور عشاء کے معقول اوقات

آپ کی پرائیویسی اس کی قیمت نہیں

• نہ کوئی اشتہار، نہ خریدنے کو کچھ
• نہ اکاؤنٹ، نہ سائن اِن، نہ ای میل پتہ
• استعمال کے اختیاری اعداد و شمار، جن کا اختیار ترتیبات میں آپ کے پاس ہے، اور جب تک آپ ہاں نہ کہیں بند رہتے ہیں۔ کوئی کریش رپورٹنگ نہیں
• صرف اندازاً مقام، جو ایپ کھلی ہونے پر ہی دیکھا جاتا ہے۔ آپ کے کوآرڈینیٹس نہ کبھی ڈویلپر کو جاتے ہیں نہ استعمال کے اعداد و شمار میں
• آپ کے شہر کا نام آپ کے فون کی اپنی مقام تلاش سروس سے معلوم کیا جاتا ہے، جو عموماً گوگل ہوتی ہے۔ پرائیویسی پالیسی ٹھیک ٹھیک بتاتی ہے کہ اس کا کیا مطلب ہے
• کلاؤڈ بیک اپ بند ہے، اس لیے کچھ بھی کسی سرور پر نقل نہیں ہوتا

مقام شیئر نہیں کرنا چاہتے؟ اس کے بجائے اپنے شہر کا نام لکھ دیں۔ یہ ایک بار آن لائن تلاش کیا جاتا ہے۔

یہ ایپ کیا ہے، سچ سچ

یاد رہے کہ SajdaTime ایک مددگار ہے، کوئی دینی اتھارٹی نہیں۔ آپ کا فون یہ اوقات سورج کی پوزیشن سے، شائع شدہ حسابی طریقوں کے ذریعے نکالتا ہے، اور یہ کسی مسجد، عالم یا اتھارٹی کے فراہم کردہ نہیں۔ یہ ایپ ایک شخص نے مصنوعی ذہانت کی مدد سے بنائی ہے، اور اس میں غلطی ہو سکتی ہے۔ جہاں SajdaTime اور آپ کی مسجد میں اختلاف ہو، وہاں اپنی مسجد کی پیروی کریں۔ اگر کبھی کوئی وقت یا سمت درست نہ لگے، یا آپ کو یقین نہ ہو، تو براہِ کرم اپنی مسجد سے یا کسی اور اہل شخص سے پوچھ لیں جو آپ کی رہنمائی کر سکے۔

نماز کے اوقات Batoul Apps کی adhan-java سے نکالے جاتے ہیں، جو وسیع پیمانے پر استعمال ہونے والی اوپن سورس لائبریری ہے، اور ہر نئے ورژن سے پہلے انہیں آزاد حوالہ جاتی نقشوں سے جانچا جاتا ہے۔ پھر بھی یہ ایپ مفت اور جیسی ہے ویسی ہی دی جاتی ہے، کسی ضمانت اور درستگی کے کسی وعدے کے بغیر، اس لیے جہاں بالکل درست ہونا آپ کے لیے اہم ہو، وہاں براہِ کرم صرف اسی پر بھروسہ نہ کریں۔

مفت، اور مفت ہی رہے گی

نہ کوئی پیڈ ورژن، نہ سبسکرپشن، نہ کوئی چیز تالے میں بند۔ SajdaTime امت کے لیے صدقۂ جاریہ کے طور پر مفت دی گئی ہے۔

بدلے میں میری بس ایک گزارش ہے: براہِ کرم مجھے، میرے گھر والوں اور میرے والدین کو اپنی دعاؤں میں یاد رکھیں۔ جزاک اللہ خیر۔
```

### Turkish (tr-TR), 1.5.0

Search phrases this listing targets: namaz vakitleri · ezan vakti · kıble · namaz uygulaması internetsiz · imsakiye

**Title** `26 / 30`
```
SajdaTime: Namaz Vakitleri
```

**Short description** `75 / 80`
```
İnternetsiz namaz vakitleri, ezan ve kıble. Sünni ve Şii için, Wear OS ile.
```

**Full description** `3974 / 4000` (23 Oct 2026; was 3980)
```
SajdaTime, Sünni ve Şii Müslümanlara Android telefonunuzda ve Wear OS saatinizde namaz vakitleri, ezan vakti uyarıları ve kıble pusulası sunar. Reklam yok, hesap yok, namaz vakitleri internetsiz çalışır.

İster namaz deyin ister salat, vakitler kendi telefonunuzda hesaplanır, bu yüzden hiç sinyal yokken de çalışır.

NAMAZ VAKİTLERİ VE KIBLE

• Bulunduğunuz yere göre Sabah, Güneş, Öğle, İkindi, Akşam ve Yatsı, sıradaki namaza canlı geri sayımla
• Bugünün tarihinin yanında Hicri tarih (İslami takvim)
• Kıble yönü: gerçek kuzeye göre düzeltilmiş, Kâbe'ye döndüğünüzde bir kez titreyen pusula
• Kaydedip yazdırılabilen PDF vakit çizelgeleri: bugün, 7 gün, ay ya da Ramazan

UYARILAR VE EZAN

• Her namaz için: yok, bildirim ya da Sabah namazına kaldıracak kadar yüksek bir alarm, uygulama kapalıyken bile
• Sünni ve Şii için yerleşik ezan ya da telefonunuzdaki herhangi bir ses
• Seçtiğiniz namazlardan 5 ila 30 dakika önce isteğe bağlı hatırlatma
• Sıradaki namazı ve geri sayımını gösteren sessiz bir bildirim
• Sessizde çal: telefon sessizdeyken de alarm çalabilsin

RAMAZAN VE BAYRAM

• Konumunuza göre sahur ve iftar vakitleri, geri sayım ve her orucun süresi
• İmsaktan bir saat önce sahur hatırlatıcısı, siz kapatmadıkça açık
• Ramazan ve Kurban Bayramı'nda bayram tebriği

WIDGET'LAR VE WEAR OS

• Ana ekran widget'ları: sıradaki namaza büyük geri sayım ve bugünün vakitleri, şehrinizin adıyla, uygulama temasında
• Telefonla ya da telefonsuz çalışan Wear OS uygulaması, saat kartı ve kıble
• Yakında Chrome ve Edge tarayıcılarında

HERKES İÇİN

• Türkçe, İngilizce, Arapça, Urduca ve Endonezce. Dil uygulamadan seçilir ya da telefonun dilini izler
• Açık ve koyu tema. Büyük yazı ve ekran okuyucularla uyumlu

MEZHEBİNİZE GÖRE HAZIRLANDI

• Sünni: Hanefi, Şafii, Maliki ve Hanbeli, her biri için doğru İkindi kuralıyla
• Şii: Caferi (İsna Aşeriyye), doğru Akşam kuralı dahil
• 13 hesaplama yöntemi: Dünya İslam Birliği, ISNA, Ümmülkura, Mısır, Karaçi, Dubai, Kuveyt, Katar, Kemenag ve MUIS (Endonezya, Singapur), Diyanet (Türkiye), Moonsighting Committee, Caferi ve Tahran
• Camiye göre ayarla: herhangi bir vakti 30 dakikaya kadar cami panosundaki saate eşitleyin ya da Hicri tarihi bir iki gün kaydırın
• Yazın uzak kuzeyde makul Sabah ve Yatsı vakitleri

BEDELİ GİZLİLİĞİNİZ DEĞİL

• Reklam yok, satın alma yok
• Hesap yok, giriş yok, e-posta adresi yok
• Ayarlar'dan yönettiğiniz isteğe bağlı kullanım sayımları, siz evet demedikçe kapalı. Çökme raporu yok
• Yalnızca yaklaşık konum, uygulama açıkken okunur. Koordinatlarınız ne geliştiriciye ne de kullanım sayımlarına gider
• Şehrinizin adını telefonunuzun kendi yer arama hizmeti (genellikle Google) bulur. Bunun ne demek olduğunu gizlilik politikası açıklar
• Bulut yedekleme kapalı, hiçbir şey bir sunucuya kopyalanmaz

Konum paylaşmak istemiyor musunuz? Şehrinizi yazın. Bir kez internetten aranır.

NE OLDUĞU KONUSUNDA DÜRÜST

SajdaTime bir yardımcıdır, dinî bir otorite değildir. Telefonunuz bu vakitleri güneşin konumundan, yayımlanmış hesaplama yöntemleriyle hesaplar. Bu vakitleri hiçbir cami, âlim ya da otorite vermez. Uygulama tek bir kişi tarafından yapay zekâ yardımıyla yazıldı ve hata yapabilir. SajdaTime ile caminiz farklı söylüyorsa caminize uyun. Bir vakit ya da yön size yanlış görünürse veya emin değilseniz, lütfen onlara ya da size yol gösterebilecek ehil başka birine danışın.

Vakitler, Batoul Apps'in yaygın olarak kullanılan açık kaynaklı kütüphanesi adhan-java ile hesaplanır ve her sürümden önce bağımsız referans çizelgelerle karşılaştırılır. Yine de uygulama ücretsiz ve olduğu gibi, hiçbir garanti ve doğruluk vaadi olmadan sunulur. Bu yüzden kesinlik sizin için önemliyse lütfen yalnızca uygulamaya güvenmeyin.

ÜCRETSİZ VE ÜCRETSİZ KALACAK

Ücretli sürüm yok, abonelik yok, kilitli hiçbir şey yok. SajdaTime, ümmet için sadaka-i câriye olarak karşılıksız sunulur.

Karşılığında tek bir şey istiyorum: lütfen beni, ailemi ve anne babamı dualarınızda anın. Allah razı olsun.
```

### Indonesian (id-ID), 1.5.0

Search phrases this listing targets: jadwal sholat · waktu sholat · arah kiblat · adzan · jadwal imsakiyah

**Title** `24 / 30`
```
SajdaTime: Jadwal Sholat
```

**Short description** `76 / 80`
```
Jadwal sholat offline, adzan dan arah kiblat. Sunni dan Syiah, juga Wear OS.
```

**Full description** `3980 / 4000` (23 Oct 2026; was 3981)
```
SajdaTime menyajikan jadwal sholat, pengingat adzan, dan kompas arah kiblat bagi Muslim Sunni dan Syiah di ponsel Android dan jam tangan Wear OS. Tanpa iklan, tanpa akun, dan jadwal sholat bisa offline.

Sholat, salat, atau namaz: waktunya dihitung di ponsel Anda sendiri, jadi tetap jalan tanpa sinyal.

JADWAL SHOLAT DAN KIBLAT

• Subuh, Terbit, Zuhur, Asar, Magrib, dan Isya di lokasi Anda, dengan hitung mundur langsung ke sholat berikutnya
• Tanggal Hijriah (kalender Islam) di samping tanggal hari ini
• Arah kiblat: kompas berpatokan utara sejati, bergetar sekali saat menghadap Ka'bah
• Jadwal PDF untuk disimpan atau dicetak: hari ini, 7 hari, sebulan, atau Ramadan

PENGINGAT DAN ADZAN

• Tiap sholat: mati, notifikasi, atau alarm cukup keras untuk Subuh, walau aplikasi ditutup
• Adzan (azan) bawaan untuk Sunni dan Syiah, atau suara apa pun di ponsel Anda
• Pengingat opsional 5 sampai 30 menit sebelum sholat yang Anda pilih
• Notifikasi senyap berisi sholat berikutnya dan hitung mundurnya
• Bunyi saat senyap: alarm tetap berbunyi walau ponsel senyap

RAMADAN DAN HARI RAYA

• Sahur dan buka puasa di lokasi Anda, hitung mundur, dan lama tiap puasa
• Pengingat sahur sejam sebelum sahur berakhir, aktif kecuali dimatikan
• Ucapan selamat Idul Fitri dan Idul Adha

WIDGET DAN WEAR OS

• Widget layar utama: hitung mundur besar ke sholat berikutnya dan jadwal hari ini, dengan nama kota, sesuai tema aplikasi
• Aplikasi, tile, dan kiblat Wear OS, dengan atau tanpa ponsel
• Segera hadir di browser Chrome dan Edge

UNTUK SEMUA

• Bahasa Indonesia, Inggris, Arab, Urdu, dan Turki, dipilih di aplikasi atau ikut bahasa ponsel
• Tema terang dan gelap. Mendukung teks besar dan pembaca layar

SESUAI MAZHAB ANDA

• Sunni: Hanafi, Syafi'i, Maliki, dan Hanbali, dengan aturan Asar yang tepat untuk tiap mazhab
• Syiah: Jafari (Itsna Asyariyah), termasuk aturan Magrib yang benar
• 13 metode perhitungan: Liga Muslim Dunia, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Kemenag/MUIS (Indonesia, Singapura), Diyanet (Turki), Moonsighting Committee, Jafari, dan Teheran
• Sesuaikan dengan masjid: samakan tiap waktu dengan papan masjid, hingga 30 menit, atau geser tanggal Hijriah sehari dua

PRIVASI ANDA BUKAN HARGANYA

• Tanpa iklan, tanpa pembelian
• Tanpa akun, tanpa login, tanpa alamat email
• Data penggunaan opsional yang Anda atur di Pengaturan, mati kecuali Anda setuju. Tanpa laporan crash
• Hanya perkiraan lokasi, dibaca saat aplikasi terbuka. Koordinat Anda tidak pernah dikirim ke pengembang atau data penggunaan
• Nama kota Anda dicari oleh layanan pencarian tempat bawaan ponsel, biasanya Google. Kebijakan privasi menjelaskan artinya
• Pencadangan cloud mati, jadi tidak ada yang disalin ke server

Tidak mau berbagi lokasi? Ketik nama kota Anda. Dicari sekali secara online.

JUJUR TENTANG APA ADANYA

SajdaTime adalah alat bantu, bukan otoritas agama. Ponsel Anda menghitung waktu ini dari posisi matahari dengan metode perhitungan yang diterbitkan. Waktu ini tidak diberikan oleh masjid, ulama, atau otoritas mana pun. Aplikasi ini ditulis oleh satu orang dengan bantuan kecerdasan buatan, dan bisa keliru. Jika SajdaTime dan masjid Anda berbeda, ikutilah masjid Anda. Jika suatu waktu atau arah tampak tidak tepat, atau Anda ragu, mohon tanyakan kepada mereka atau orang lain yang berwenang memberi nasihat.

Waktu sholat dihitung dengan adhan-java dari Batoul Apps, pustaka sumber terbuka yang banyak dipakai, dan diperiksa terhadap jadwal rujukan independen sebelum setiap rilis. Meski begitu, aplikasi ini diberikan gratis dan apa adanya, tanpa jaminan dan tanpa janji ketepatan, jadi bila ketepatan penting bagi Anda, mohon jangan hanya mengandalkan aplikasi ini.

GRATIS, DAN TETAP GRATIS

Tidak ada versi berbayar, langganan, atau fitur yang dikunci. SajdaTime diberikan tanpa biaya sebagai sedekah jariah untuk umat.

Saya hanya minta satu hal sebagai balasan: mohon doakan saya, keluarga saya, dan orang tua saya. Jazakallahu khairan.
```

### Malay (ms-MY), 1.5.0

Search phrases this listing targets: waktu solat · arah kiblat · jadual waktu solat · azan

**Title** `30 / 30`
```
SajdaTime: Waktu Solat, Kiblat
```

**Short description** `73 / 80`
```
Waktu solat, azan dan arah kiblat untuk Sunni dan Syiah, juga di Wear OS.
```

**Full description** `3979 / 4000` (23 Oct 2026; was 3986)
```
SajdaTime memberi waktu solat, peringatan azan dan kompas arah kiblat untuk Muslim Sunni dan Syiah di telefon Android dan jam tangan Wear OS. Tiada iklan, tiada akaun, dan waktu solat berfungsi luar talian.

Solat, salat atau namaz: waktunya dikira di telefon anda, jadi tetap berfungsi tanpa isyarat.

WAKTU SOLAT DAN KIBLAT

• Subuh, Syuruk, Zohor, Asar, Maghrib dan Isyak di lokasi anda, dengan kiraan detik ke solat seterusnya
• Tarikh Hijrah (kalendar Islam) di sebelah tarikh hari ini
• Arah kiblat: kompas berpandukan utara benar, bergetar sekali apabila menghadap Kaabah
• Jadual solat PDF untuk disimpan atau dicetak: hari ini, 7 hari, sebulan atau Ramadan

PERINGATAN DAN AZAN

• Setiap solat: tiada, pemberitahuan atau penggera cukup kuat untuk Subuh, walau aplikasi ditutup
• Azan terbina dalam untuk Sunni dan Syiah, atau sebarang bunyi di telefon anda
• Peringatan pilihan 5 hingga 30 minit sebelum solat yang anda pilih
• Pemberitahuan senyap dengan solat seterusnya dan kiraan detiknya
• Bunyi semasa senyap: penggera tetap berbunyi walau telefon senyap

RAMADAN DAN HARI RAYA

• Sahur dan berbuka di lokasi anda, kiraan detik dan tempoh setiap puasa
• Peringatan sahur sejam sebelum sahur tamat, hidup kecuali dimatikan
• Ucapan raya pada Aidilfitri dan Aidiladha

WIDGET DAN WEAR OS

• Widget skrin utama: kiraan detik besar ke solat seterusnya dan waktu hari ini, dengan nama bandar, ikut tema aplikasi
• Aplikasi, tile dan kiblat Wear OS, dengan atau tanpa telefon
• Akan datang ke pelayar Chrome dan Edge

UNTUK SEMUA

• Bahasa aplikasi: Inggeris, Arab, Urdu, Turki dan Indonesia (tiada Melayu), pilih dalam aplikasi atau ikut telefon
• Tema cerah dan gelap. Menyokong teks besar dan pembaca skrin

MENGIKUT MAZHAB ANDA

• Sunni: Hanafi, Syafie, Maliki dan Hanbali, dengan kaedah Asar yang betul bagi tiap satu
• Syiah: Jafari / Ithna Asyari, termasuk kaedah Maghrib yang betul
• 13 kaedah pengiraan: Muslim World League, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Kemenag/MUIS (Indonesia, Singapura), Diyanet (Turki), Moonsighting Committee, Jafari dan Tehran
• Ikut masjid anda: selaraskan sebarang solat dengan papan masjid, hingga 30 minit, atau anjak tarikh Hijrah sehari dua

PRIVASI ANDA BUKAN HARGANYA

• Tiada iklan, tiada pembelian
• Tiada akaun, tiada log masuk, tiada alamat e-mel
• Kiraan penggunaan pilihan yang anda kawal dalam Tetapan, mati kecuali anda setuju. Tiada laporan ranap
• Lokasi anggaran sahaja, dibaca semasa aplikasi dibuka. Koordinat anda tidak pernah dihantar kepada pembangun atau kiraan penggunaan
• Nama bandar anda dicari oleh perkhidmatan tempat telefon anda, biasanya Google. Dasar privasi menerangkan maksudnya
• Sandaran awan dimatikan, jadi tiada yang disalin ke pelayan

Tidak mahu kongsi lokasi? Taip nama bandar anda. Ia dicari sekali dalam talian.

JUJUR TENTANG APA ADANYA

SajdaTime ialah pembantu, bukan pihak berkuasa agama. Waktu ini dikira oleh telefon anda dari kedudukan matahari dengan kaedah pengiraan yang diterbitkan, dan tidak dibekalkan oleh sebarang masjid, ulama atau pihak berkuasa. Aplikasi ini ditulis oleh seorang individu dengan bantuan kecerdasan buatan, dan boleh tersilap. Jika SajdaTime dan masjid anda berbeza, ikutlah masjid anda. Jika sesuatu waktu atau arah nampak tidak kena, atau anda tidak pasti, sila tanya mereka atau orang lain yang layak menasihati anda.

Waktu solat dikira dengan adhan-java oleh Batoul Apps, pustaka sumber terbuka yang meluas digunakan, dan disemak dengan jadual rujukan bebas sebelum setiap keluaran. Namun, aplikasi ini diberi percuma dan seadanya, tanpa waranti dan tanpa janji ketepatan, jadi jika ketepatan penting bagi anda, sila jangan hanya bergantung padanya.

PERCUMA, DAN KEKAL PERCUMA

Tiada versi berbayar, tiada langganan dan tiada yang dikunci. SajdaTime diberi percuma sebagai sedekah jariah untuk ummah.

Saya hanya minta satu perkara sebagai balasan: sudilah doakan saya, keluarga saya dan ibu bapa saya. Jazakallahu khairan.
```

### Bengali (bn-BD), 1.5.0

Search phrases this listing targets: নামাজের সময়সূচি · নামাজের সময় · কিবলা কম্পাস · আজান

**Title** `27 / 30`
```
SajdaTime: নামাজের সময়সূচি
```

**Short description** `64 / 80`
```
অফলাইন নামাজের সময়, আজান, কিবলা কম্পাস, সুন্নি ও শিয়া, Wear OS
```

**Full description** `3965 / 4000` (23 Oct 2026; was 3973)
```
SajdaTime সুন্নি ও শিয়া মুসলমানদের জন্য নামাজের সময়সূচি, আজানের অ্যালার্ট ও কিবলা কম্পাস নিয়ে আসে, আপনার Android ফোন ও Wear OS ঘড়িতে। কোনো বিজ্ঞাপন নেই, অ্যাকাউন্ট লাগে না, আর নামাজের সময় অফলাইনেও পাওয়া যায়।

নামাজ, সালাহ বা সালাত, যে নামেই ডাকুন, সময় আপনার নিজের ফোনেই হিসাব হয়, তাই নেটওয়ার্ক না থাকলেও চলে।

নামাজের সময় ও কিবলা

• ফজর, সূর্যোদয়, যোহর, আসর, মাগরিব ও এশা, যেখানেই থাকুন, পরের নামাজ পর্যন্ত লাইভ কাউন্টডাউনসহ
• আজকের তারিখের পাশে হিজরি তারিখ (ইসলামি ক্যালেন্ডার)
• কিবলার দিক: প্রকৃত উত্তর অনুযায়ী ঠিক করা কম্পাস, কাবার দিকে মুখ করলে একবার ভাইব্রেট করে
• সেভ বা প্রিন্ট করার মতো PDF সময়সূচি: আজ, ৭ দিন, পুরো মাস বা রমজান

অ্যালার্ট ও আজান

• প্রতি ওয়াক্তের জন্য: কিছুই না, নোটিফিকেশন, অথবা ফজরের জন্য যথেষ্ট জোরালো অ্যালার্ম, অ্যাপ বন্ধ থাকলেও
• সুন্নি ও শিয়াদের জন্য অ্যাপেই আজান (আযান), অথবা ফোনের যেকোনো শব্দ
• বেছে নেওয়া নামাজের ৫ থেকে ৩০ মিনিট আগে ঐচ্ছিক রিমাইন্ডার
• পরের নামাজ ও তার কাউন্টডাউনসহ একটি নীরব নোটিফিকেশন
• সাইলেন্টেও বাজুক: ফোন সাইলেন্ট থাকলেও অ্যালার্ম বাজতে দিন

রমজান ও ঈদ

• আপনার অবস্থানের সাহরি (সেহরি) ও ইফতারের সময়, কাউন্টডাউন, আর প্রতিটি রোজা কতক্ষণের
• সাহরি শেষের ১৫ থেকে ৬০ মিনিট আগে সাহরির রিমাইন্ডার, বন্ধ না করলে চালু থাকে
• ঈদুল ফিতর ও ঈদুল আজহায় ঈদের শুভেচ্ছা

উইজেট ও Wear OS

• হোম স্ক্রিন উইজেট: পরের নামাজের বড় কাউন্টডাউন আর আজকের সময়, আপনার শহরের নামসহ, অ্যাপের থিমে
• Wear OS অ্যাপ, টাইল ও কিবলা, ফোনের অবস্থান মেনে বা নিজে নিজে
• শিগগিরই Chrome ও Edge ব্রাউজারে

সবার জন্য

• অ্যাপটি নিজে ইংরেজি, আরবি, উর্দু, তুর্কি ও ইন্দোনেশীয় ভাষায়, বাংলায় নয়। ভাষা অ্যাপে বেছে নিন, বা ফোনের সেটিং অনুযায়ী রাখুন
• লাইট ও ডার্ক থিম। বড় লেখা ও স্ক্রিন রিডারের সঙ্গে কাজ করে

আপনার মাযহাব অনুযায়ী তৈরি

• সুন্নি: হানাফি, শাফেয়ি, মালেকি ও হাম্বলি, প্রতিটির জন্য আসরের সঠিক নিয়ম
• শিয়া: জাফরি / ইসনা আশারি, মাগরিবের সঠিক নিয়মসহ
• ১৩টি গণনা পদ্ধতি: মুসলিম ওয়ার্ল্ড লীগ, ISNA, উম্মুল কুরা, মিশরীয়, করাচি, দুবাই, কুয়েত, কাতার, Kemenag/MUIS (ইন্দোনেশিয়া, সিঙ্গাপুর), দিয়ানেত (তুরস্ক), মুনসাইটিং কমিটি, জাফরি ও তেহরান
• মসজিদের সঙ্গে মেলান: যেকোনো নামাজ মসজিদের বোর্ডের সময়ে মিলিয়ে নিন, ৩০ মিনিটের মধ্যে, অথবা ইসলামি তারিখ এক বা দুই দিন সরিয়ে নিন
• গ্রীষ্মকালে সুদূর উত্তরেও ফজর ও এশার যুক্তিসঙ্গত সময়

এর দাম আপনার গোপনীয়তা নয়

• কোনো বিজ্ঞাপন নেই, কেনার কিছু নেই
• কোনো অ্যাকাউন্ট, সাইন ইন বা ইমেইল ঠিকানা লাগে না
• ঐচ্ছিক ব্যবহারের গণনা, সেটিংসে আপনার নিয়ন্ত্রণে, রাজি না হলে বন্ধ থাকে। কোনো ক্র্যাশ রিপোর্টিং নেই
• শুধু আনুমানিক অবস্থান, শুধু অ্যাপ খোলা থাকার সময় পড়া হয়। আপনার স্থানাঙ্ক কখনও ডেভেলপারের কাছে বা ব্যবহারের গণনায় যায় না
• শহরের নাম খুঁজে দেয় ফোনের নিজস্ব স্থান সেবা, সাধারণত Google। এর ঠিক কী মানে, তা গোপনীয়তা নীতিতে ব্যাখ্যা আছে
• ক্লাউড ব্যাকআপ বন্ধ, তাই কোনো সার্ভারে কিছুই কপি হয় না

অবস্থান শেয়ার করতে চান না? তাহলে শহরের নাম লিখে দিন। সেটি একবার অনলাইনে খোঁজা হয়।

এটি আসলে কী, সৎভাবে বলি

SajdaTime একটি সহায়ক, কোনো ধর্মীয় কর্তৃপক্ষ নয়। আপনার ফোন প্রকাশিত গণনা পদ্ধতি অনুযায়ী সূর্যের অবস্থান থেকে এই সময়গুলো হিসাব করে। এগুলো কোনো মসজিদ, আলেম বা কর্তৃপক্ষের দেওয়া নয়। অ্যাপটি একজন ব্যক্তি লিখেছেন, কৃত্রিম বুদ্ধিমত্তার সাহায্য নিয়ে, এবং এতে ভুল হতে পারে। SajdaTime আর আপনার মসজিদের মধ্যে অমিল হলে আপনার মসজিদকেই অনুসরণ করুন। কোনো সময় বা দিক কখনও ঠিক মনে না হলে, বা আপনি নিশ্চিত না হলে, অনুগ্রহ করে মসজিদে অথবা পরামর্শ দেওয়ার যোগ্য অন্য কাউকে জিজ্ঞেস করুন।

নামাজের সময় হিসাব করা হয় Batoul Apps নির্মিত adhan-java দিয়ে, যা বহুল ব্যবহৃত একটি ওপেন সোর্স লাইব্রেরি, এবং প্রতিটি রিলিজের আগে স্বতন্ত্র রেফারেন্স সময়সূচির সঙ্গে মিলিয়ে দেখা হয়। তবুও অ্যাপটি বিনামূল্যে এবং যেমন আছে তেমনভাবে দেওয়া হয়, কোনো ওয়ারেন্টি বা নির্ভুলতার প্রতিশ্রুতি ছাড়া, তাই আপনার কাছে যেখানে নির্ভুল হওয়া গুরুত্বপূর্ণ, সেখানে অনুগ্রহ করে শুধু এর ওপর নির্ভর করবেন না।

বিনামূল্যে, এবং বিনামূল্যেই থাকবে

কোনো পেইড সংস্করণ নেই, সাবস্ক্রিপশন নেই, কিছুই তালাবদ্ধ নেই। SajdaTime উম্মাহর জন্য সদকায়ে জারিয়া হিসেবে বিনামূল্যে দেওয়া হয়েছে।

বিনিময়ে আমার একটাই অনুরোধ: অনুগ্রহ করে আপনার দোয়ায় আমাকে, আমার পরিবারকে ও আমার মা বাবাকে রাখবেন। জাযাকাল্লাহু খাইরান।
```

### French (fr-FR), 1.5.0

Search phrases this listing targets: horaires de prière · heures de prière · heure de prière · qibla · adhan · azan · application prière islam sans pub

**Title** `29 / 30`
```
SajdaTime: Horaires de prière
```

**Short description** `78 / 80`
```
Heures de prière hors ligne, adhan et Qibla, sunnites et chiites, avec Wear OS
```

**Full description** `3982 / 4000` (23 Oct 2026; was 3986)
```
SajdaTime : horaires de prière, alertes d'adhan et boussole Qibla pour sunnites et chiites, sur téléphone Android et montre Wear OS. Sans pub ni compte, horaires hors ligne.

Namaz, salah ou salat : les heures sont calculées sur votre téléphone, donc sans aucun réseau.

HORAIRES DE PRIÈRE ET QIBLA

• Fajr, lever du soleil, Dhuhr, Asr, Maghrib et Isha où que vous soyez, avec compte à rebours en direct vers la prochaine prière
• Date hégirienne (calendrier islamique) près de celle du jour
• Qibla : boussole calée sur le nord géographique, qui vibre une fois face à la Kaaba
• Horaires en PDF à enregistrer ou imprimer : jour, 7 jours, mois ou Ramadan

ALERTES ET ADHAN

• Par prière : rien, notification ou alarme assez forte pour le Fajr, même l'appli fermée
• Adhan (azan) intégré pour sunnites et chiites, ou tout son du téléphone
• Rappel facultatif 5 à 30 minutes avant les prières choisies
• Notification silencieuse avec la prochaine prière et son compte à rebours
• Sonner en silencieux : l'alarme peut sonner même téléphone en silencieux

RAMADAN ET AÏD

• Suhoor (s'hour) et iftar pour votre position, compte à rebours et durée du jeûne
• Rappel du suhoor une heure avant sa fin, activé sauf si vous le coupez
• Vœux de fête à l'Aïd al-Fitr et à l'Aïd al-Adha

WIDGETS ET WEAR OS

• Widgets d'accueil : grand compte à rebours vers la prochaine prière, horaires du jour, votre ville, au thème de l'appli
• Appli, tuile et Qibla Wear OS, avec ou sans téléphone
• Bientôt sur Chrome et Edge

POUR TOUS

• L'appli est en anglais, arabe, ourdou, turc et indonésien (pas en français), au choix ou selon le téléphone
• Thèmes clair et sombre. Compatible texte agrandi et lecteurs d'écran

ADAPTÉ À VOTRE ÉCOLE

• Sunnite : hanafite, chaféite, malikite, hanbalite, chacune avec sa bonne règle d'Asr
• Chiite : jafarite / duodécimain, avec la bonne règle du Maghrib
• 13 méthodes : Ligue islamique mondiale, ISNA, Umm al Qura, Égypte, Karachi, Dubaï, Koweït, Qatar, Kemenag/MUIS (Indonésie, Singapour), Diyanet (Turquie), Moonsighting Committee, Jafari et Téhéran
• Suivre votre mosquée : calez chaque prière sur son affichage (30 minutes au plus) ou décalez la date hégirienne d'un ou deux jours

VOTRE VIE PRIVÉE N'EST PAS LE PRIX

• Aucune pub, rien à acheter
• Ni compte, ni connexion, ni adresse mail
• Compteurs d'usage facultatifs, gérés dans les paramètres, désactivés par défaut. Aucun rapport de plantage
• Position approximative seulement, lue l'appli ouverte. Vos coordonnées ne vont jamais au développeur ni dans les compteurs
• Le nom de la ville vient du service de localisation du téléphone, en général Google. La politique de confidentialité l'explique
• Sauvegarde cloud désactivée : rien n'est copié sur un serveur

Sans localisation ? Saisissez votre ville : cherchée une fois en ligne.

EN TOUTE HONNÊTETÉ

SajdaTime est une aide, pas une autorité religieuse. Votre téléphone calcule ces heures d'après la position du soleil, selon des méthodes publiées ; aucune mosquée, aucun savant ni aucune autorité ne les fournit. L'appli a été écrite par une seule personne, aidée de l'intelligence artificielle, et peut se tromper. Si SajdaTime et votre mosquée diffèrent, suivez votre mosquée. Si une heure ou une direction vous semble fausse, ou en cas de doute, merci de demander à votre mosquée ou à une autre personne qualifiée pour vous conseiller.

Les heures sont calculées avec adhan-java de Batoul Apps, bibliothèque open source très utilisée, et comparées avant chaque version à des calendriers de référence indépendants. Malgré tout, l'appli est offerte gratuitement et telle quelle, sans garantie ni promesse d'exactitude : si l'exactitude compte pour vous, merci de ne pas vous fier à elle seule.

GRATUIT, ET ÇA LE RESTERA

Ni version payante, ni abonnement, rien de verrouillé. SajdaTime est offert en sadaqa jariya pour la Oumma.

Je ne demande qu'une chose en retour : pensez à moi, à ma famille et à mes parents dans vos douas. Jazak Allah khayr.
```

### Hindi (hi-IN), 1.5.0

Search phrases this listing targets: नमाज़ का समय · नमाज का टाइम · किबला · अज़ान · नमाज का टाइम टेबल

**Title** `23 / 30`
```
SajdaTime: नमाज़ का समय
```

**Short description** `61 / 80`
```
ऑफ़लाइन नमाज़ का समय, अज़ान और किबला, सुन्नी और शिया, Wear OS
```

**Full description** `3978 / 4000` (23 Oct 2026; was 3979)
```
SajdaTime सुन्नी और शिया मुसलमानों के लिए नमाज़ का समय, अज़ान अलर्ट और क़िबला कम्पास देता है, आपके Android फ़ोन और Wear OS घड़ी पर। कोई विज्ञापन नहीं, कोई खाता नहीं, और नमाज़ के समय ऑफ़लाइन मिलते हैं।

चाहे आप नमाज़ कहें या सलात, समय आपके अपने फ़ोन पर ही निकलता है, इसलिए बिना सिग्नल के भी काम करता है।

नमाज़ का समय और क़िबला

• फ़ज्र, सूर्योदय, ज़ुहर, अस्र, मग़रिब और इशा, आप जहाँ भी हों, अगली नमाज़ तक लाइव काउंटडाउन के साथ
• आज की तारीख़ के साथ हिजरी तारीख़ (इस्लामी कैलेंडर)
• क़िबला की दिशा: असली उत्तर के हिसाब से ठीक किया गया कम्पास, जो काबा की तरफ़ मुँह होते ही एक बार वाइब्रेट करता है
• सेव या प्रिंट करने के लिए PDF टाइम टेबल: आज, 7 दिन, पूरा महीना या रमज़ान

अलर्ट और अज़ान

• हर नमाज़ के लिए: कुछ नहीं, नोटिफ़िकेशन, या फ़ज्र के लिए काफ़ी तेज़ अलार्म, ऐप बंद होने पर भी
• सुन्नी और शिया दोनों के लिए ऐप में ही अज़ान (azan), या फ़ोन की कोई भी आवाज़
• चुनी हुई नमाज़ों से 5 से 30 मिनट पहले वैकल्पिक रिमाइंडर
• एक साइलेंट नोटिफ़िकेशन जिसमें अगली नमाज़ और उसका काउंटडाउन हो
• साइलेंट पर भी बजे: फ़ोन साइलेंट होने पर भी अलार्म बजने दें

रमज़ान और ईद

• आपकी जगह के लिए सहरी और इफ़्तार का समय, काउंटडाउन, और हर रोज़े की अवधि
• सहरी ख़त्म होने से एक घंटा पहले सहरी का रिमाइंडर, जब तक आप बंद न करें चालू
• ईद उल फ़ित्र और ईद उल अज़हा पर ईद की मुबारकबाद

विजेट और Wear OS

• होम स्क्रीन विजेट: अगली नमाज़ का बड़ा काउंटडाउन और आज के समय, आपके शहर के नाम के साथ, ऐप की थीम में
• Wear OS ऐप, टाइल और क़िबला, फ़ोन के अनुसार या अपने आप
• जल्द ही Chrome और Edge ब्राउज़र पर भी

सबके लिए

• ऐप ख़ुद अंग्रेज़ी, अरबी, उर्दू, तुर्की और इंडोनेशियाई में है, हिंदी में नहीं। भाषा ऐप में चुनें या फ़ोन के हिसाब से
• लाइट और डार्क थीम। बड़े अक्षरों और स्क्रीन रीडर के साथ काम करता है

आपके मसलक के लिए बना

• सुन्नी: हनफ़ी, शाफ़ई, मालिकी और हंबली, हर एक के लिए अस्र का सही नियम
• शिया: जाफ़री / इसना अशरी, मग़रिब के सही नियम के साथ
• हिसाब के 13 तरीक़े: मुस्लिम वर्ल्ड लीग, ISNA, उम्म अल क़ुरा, मिस्र, कराची, दुबई, कुवैत, क़तर, Kemenag/MUIS (इंडोनेशिया, सिंगापुर), दियानत (तुर्की), मूनसाइटिंग कमेटी, जाफ़री और तेहरान
• अपनी मस्जिद से मिलाएँ: कोई भी नमाज़ मस्जिद के बोर्ड के समय पर सेट करें, 30 मिनट के अंदर, या इस्लामी तारीख़ एक या दो दिन आगे पीछे करें
• गर्मियों में सुदूर उत्तर में भी फ़ज्र और इशा के मुनासिब समय

आपकी निजता इसकी क़ीमत नहीं

• कोई विज्ञापन नहीं, ख़रीदने को कुछ नहीं
• न खाता, न साइन इन, न ईमेल पता
• वैकल्पिक उपयोग आँकड़े, सेटिंग्स में आपके नियंत्रण में, आपकी हाँ के बिना बंद। कोई क्रैश रिपोर्टिंग नहीं
• सिर्फ़ अनुमानित लोकेशन, ऐप खुला होने पर ही पढ़ी जाती है। आपके कोऑर्डिनेट्स कभी डेवलपर तक या उपयोग आँकड़ों में नहीं जाते
• शहर का नाम फ़ोन की अपनी जगह खोजने वाली सेवा ढूँढती है, आम तौर पर Google। इसका ठीक क्या मतलब है, यह प्राइवेसी पॉलिसी में बताया गया है
• क्लाउड बैकअप बंद है, इसलिए किसी सर्वर पर कुछ भी कॉपी नहीं होता

लोकेशन शेयर नहीं करना चाहते? तो अपने शहर का नाम लिख दीजिए। उसे एक बार ऑनलाइन ढूँढा जाता है।

यह क्या है, ईमानदारी से

SajdaTime एक मददगार है, कोई दीनी अथॉरिटी नहीं। आपका फ़ोन ये समय सूरज की स्थिति से, प्रकाशित गणना विधियों के ज़रिए निकालता है। ये किसी मस्जिद, आलिम या अथॉरिटी की ओर से नहीं दिए जाते। यह ऐप एक व्यक्ति ने आर्टिफ़िशियल इंटेलिजेंस की मदद से लिखा है, और इससे ग़लती हो सकती है। जहाँ SajdaTime और आपकी मस्जिद में अंतर हो, वहाँ अपनी मस्जिद के अनुसार चलें। अगर कभी कोई समय या दिशा ठीक न लगे, या आपको यक़ीन न हो, तो कृपया अपनी मस्जिद से या सलाह देने के योग्य किसी और व्यक्ति से पूछ लें।

नमाज़ के समय Batoul Apps की adhan-java से निकाले जाते हैं, जो बहुत इस्तेमाल होने वाली एक ओपन सोर्स लाइब्रेरी है, और हर रिलीज़ से पहले स्वतंत्र संदर्भ टाइम टेबल से मिलाकर जाँचे जाते हैं। फिर भी यह ऐप मुफ़्त और जैसा है वैसा ही दिया गया है, बिना किसी वारंटी और बिना सटीकता के किसी वादे के, इसलिए जहाँ बिल्कुल सही होना आपके लिए मायने रखता है, वहाँ कृपया सिर्फ़ इसी पर भरोसा न करें।

मुफ़्त, और मुफ़्त ही रहेगा

न पेड वर्ज़न, न सब्सक्रिप्शन, और कुछ भी लॉक नहीं। SajdaTime उम्मत के लिए सदक़ा जारिया के तौर पर मुफ़्त दिया गया है।

बदले में मैं बस एक ही चीज़ माँगता हूँ: कृपया मुझे, मेरे परिवार को और मेरे माँ बाप को अपनी दुआओं में याद रखें। जज़ाकल्लाह ख़ैर।
```

---

## Why these eight

| Language | Locale | Reaches | Search term that matters |
|---|---|---|---|
| Indonesian | `id-ID` | Indonesia — the largest Muslim population on earth | *Jadwal Sholat* |
| Malay | `ms-MY` | Malaysia, Brunei, Singapore | *Waktu Solat* |
| Urdu | `ur` | Pakistan, and Urdu readers across India and the diaspora | *نماز* |
| Bengali | `bn-BD` | Bangladesh and West Bengal | *নামাজ* |
| Arabic | `ar` | The Arab world, and the liturgical language everywhere | *أوقات الصلاة* |
| Turkish | `tr-TR` | Turkey, Cyprus, the large German-Turkish diaspora | *Namaz Vakitleri* |
| French | `fr-FR` | North and West Africa, and the European diaspora | *heures de prière* |
| Hindi | `hi-IN` | Indian users who do not read Urdu script | *नमाज़ का समय* |

Between them, these eight plus English cover the first language of the large majority of
Muslims worldwide.

---

## Indonesian (id-ID)

Search phrases this listing targets: jadwal sholat · waktu sholat · arah kiblat · jadwal imsakiyah

**Title** `24 / 30`

```
SajdaTime: Jadwal Sholat
```

**Short description** `79 / 80`

```
Jadwal sholat offline dan kompas arah kiblat untuk Sunni dan Syiah. Tanpa akun.
```

Why this title: "jadwal sholat" is the dominant Indonesian query (Google suggestions lead with it and Play's
top results for it are "Jadwal Sholat, Kiblat & Adzan", "ShalatKu", "Jadwal Sholat dan Kiblat"). "Jadwal Sholat, Kiblat"
would be 32 characters, so "arah kiblat" sits in the short description. "jadwal imsakiyah" is Indonesia's own Ramadan
phrase, so the release block's Ramadan line uses it and the January line repeats it. "Tanpa iklan" came out of the short
description. "Tidak ada iklan, selamanya" stays in the privacy section.

**Full description, release block** `3840 / 4000`

```
SajdaTime adalah aplikasi jadwal sholat dan kompas arah kiblat yang bekerja offline, di ponsel dan jam tangan Wear OS Anda.
Aplikasi ini memberi tahu kapan waktu sholat tiba dan ke arah mana Anda menghadap. Hanya itu yang dilakukannya, tanpa iklan, tanpa akun, dan tanpa pernah menerima lokasi Anda.

Waktu sholat dihitung langsung di ponsel Anda, sehingga aplikasi tetap berfungsi di pesawat, di ruang bawah tanah, atau tanpa sinyal sama sekali.

YANG ANDA DAPATKAN

• Lima waktu sholat wajib beserta terbit matahari, dihitung untuk lokasi Anda
• Tanggal Hijriah (kalender Islam) di samping tanggal biasa
• Hitung mundur langsung menuju waktu sholat berikutnya
• Kompas kiblat yang dikoreksi ke utara sejati, bukan utara magnetis
• Notifikasi pada setiap waktu sholat, bahkan saat aplikasi ditutup
• Mode alarm opsional dengan nada atau adzan di ponsel Anda, cukup keras untuk Subuh
• Lencana senyap opsional di panel notifikasi dengan sholat berikutnya
• Jadwal PDF untuk hari ini, tujuh hari ke depan, atau sebulan penuh
• Dua widget layar utama: sholat berikutnya dengan hitung mundur, dan semua waktu hari ini
• Saat Ramadan, aplikasi ini juga menjadi jadwal imsakiyah: Subuh mengakhiri sahur, Maghrib waktu berbuka
• Aplikasi Wear OS dan tile jam tangan yang bekerja mandiri
• Dalam bahasa Indonesia, Inggris, Urdu, dan Turki, dipilih di Pengaturan

SESUAI MAZHAB ANDA

Ketentuan Sunni dan Syiah keduanya didukung dengan benar, bukan sekadar tambahan.

• Sunni: Hanafi, Syafi'i, Maliki dan Hanbali, dengan aturan Ashar yang tepat untuk masing-masing
• Syiah: Jafari / Itsna Asyariyah, termasuk aturan Maghrib yang benar
• Metode perhitungan: Muslim World League, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Singapura, Turki, Moonsighting Committee dan lainnya
• Metode dipilih otomatis sesuai mazhab Anda (Muslim World League untuk Sunni, Jafari untuk Syiah), dan dapat Anda ubah
• Aturan lintang tinggi untuk negara utara saat musim panas

PRIVASI ANDA BUKAN HARGANYA

Kebanyakan aplikasi sholat gratis dibiayai iklan, artinya dibiayai data Anda. Yang ini tidak.

• Tidak ada iklan, selamanya
• Tidak ada akun, login, atau alamat email
• Penghitungan penggunaan opsional, Anda atur di Pengaturan. Tanpa laporan kerusakan
• Hanya lokasi perkiraan, dibaca saat aplikasi terbuka, tidak pernah di latar belakang
• Waktu dihitung di ponsel Anda dan kami tidak pernah menerima lokasi Anda. Nama kota dicari lewat Android, yang di sebagian besar ponsel bertanya ke Google
• Pencadangan awan sengaja dimatikan agar tidak ada yang disalin dari ponsel Anda

Jika Anda tidak ingin membagikan lokasi, ketikkan nama kota dan aplikasi bekerja persis sama.

JUJUR TENTANG APA ADANYA

SajdaTime adalah alat bantu, bukan otoritas keagamaan. Ponsel Anda menghitung waktu-waktu ini dari posisi matahari dengan metode perhitungan yang telah dipublikasikan. Waktu-waktu ini tidak diberikan oleh masjid, ulama, atau otoritas mana pun. Aplikasi ini ditulis oleh satu orang dengan bantuan kecerdasan buatan dan bisa saja keliru. Jika SajdaTime dan masjid Anda berbeda, ikuti masjid Anda. Jika suatu waktu atau arah terlihat tidak tepat, atau Anda ragu, mohon tanyakan kepada mereka atau kepada orang lain yang berkompeten.

Waktu sholat dihitung dengan adhan-java dari Batoul Apps, pustaka sumber terbuka, dan diperiksa terhadap jadwal rujukan independen sebelum setiap rilis. Meski begitu, aplikasi ini diberikan gratis apa adanya, tanpa jaminan dan tanpa janji ketepatan, jadi jika ketepatan penting bagi Anda, mohon jangan mengandalkannya semata.

GRATIS, DAN TETAP GRATIS

Tidak ada versi berbayar, tidak ada langganan, dan tidak ada yang dikunci. SajdaTime diberikan cuma-cuma sebagai sedekah jariyah untuk umat.

Hanya satu hal yang diminta sebagai balasannya: mohon doakan saya, keluarga saya, dan kedua orang tua saya. Jazakallah khair.
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3939 / 4000`:

```
• Saat Ramadan: akhir sahur dan waktu buka puasa untuk lokasi Anda, hitung mundur, lama puasa hari ini, jadwal imsakiyah lengkap (lihat atau simpan sebagai PDF), dan pengingat sahur opsional sebelum Subuh
```

---

## Malay (ms-MY)

Search phrases this listing targets: waktu solat · arah kiblat · jadual waktu solat · azan

**Title** `30 / 30`

```
SajdaTime: Waktu Solat, Kiblat
```

**Short description** `77 / 80`

```
Waktu solat luar talian dan kompas arah kiblat, Sunni dan Syiah. Tiada akaun.
```

Why this title: unchanged. "Waktu solat" is the Malaysian phrase (every top result for it is "Waktu Solat ...")
and "Kiblat" fits. "Luar talian" is the Malay for offline. The Umm al-Qura line was dropped for room because Malaysia
follows JAKIM, not Umm al-Qura, and the method is still listed. "Tiada iklan" came out of the short description.

**Full description, release block** `3854 / 4000`

```
SajdaTime ialah aplikasi waktu solat dan kompas arah kiblat yang berfungsi luar talian, di telefon dan jam tangan Wear OS anda.
Ia memberitahu anda bila masuk waktu solat dan ke arah mana untuk mengadap. Itu sahaja yang dilakukannya, tanpa iklan, tanpa akaun, dan tanpa pernah menerima lokasi anda.

Waktu solat dikira terus di telefon anda, jadi aplikasi ini terus berfungsi di dalam kapal terbang, di bawah tanah, atau tanpa isyarat langsung.

APA YANG ANDA DAPAT

• Lima waktu solat fardu serta syuruk, dikira untuk lokasi anda
• Tarikh Hijrah (kalendar Islam) di sebelah tarikh biasa
• Kiraan detik secara langsung menuju waktu solat berikutnya
• Kompas kiblat yang diperbetulkan kepada utara benar, bukan utara magnet
• Pemberitahuan pada setiap waktu solat, walaupun aplikasi ditutup
• Mod penggera pilihan dengan nada atau azan di telefon anda, cukup kuat untuk Subuh
• Lencana senyap pilihan di panel pemberitahuan dengan solat berikutnya
• Jadual PDF untuk hari ini, tujuh hari akan datang, atau sebulan penuh
• Dua widget skrin utama: solat berikutnya dengan kiraan detik, dan semua waktu hari ini
• Semasa Ramadan, ia juga menjadi jadual imsak dan berbuka: Subuh menamatkan sahur, Maghrib waktu berbuka
• Aplikasi Wear OS dan tile jam tangan yang berfungsi sendiri
• Dalam bahasa Inggeris, Urdu, Turki dan Indonesia, dipilih dalam Tetapan

MENGIKUT MAZHAB ANDA

Kaedah Sunni dan Syiah kedua-duanya disokong dengan betul, bukan sekadar tambahan.

• Sunni: Hanafi, Syafi'i, Maliki dan Hanbali, dengan kaedah Asar yang tepat bagi setiap satu
• Syiah: Jafari / Ithna Asyari, termasuk kaedah Maghrib yang betul
• Kaedah pengiraan: Muslim World League, ISNA, Umm al-Qura, Mesir, Karachi, Dubai, Kuwait, Qatar, Singapura, Turki, Moonsighting Committee dan banyak lagi
• Kaedah dipilih automatik mengikut mazhab anda (Muslim World League untuk Sunni, Jafari untuk Syiah), dan boleh anda ubah
• Peraturan latitud tinggi untuk negara utara yang matahari tidak terbenam sepenuhnya pada musim panas

PRIVASI ANDA BUKAN HARGANYA

Kebanyakan aplikasi solat percuma dibiayai iklan, bermakna dibiayai data anda. Yang ini tidak.

• Tiada iklan, selamanya
• Tiada akaun, log masuk atau alamat e-mel
• Kiraan penggunaan pilihan yang anda kawal dalam Tetapan. Tiada laporan ranap
• Lokasi anggaran sahaja, dibaca semasa aplikasi dibuka, tidak pernah di latar belakang
• Waktu dikira pada telefon anda dan kami tidak pernah menerima lokasi anda. Nama bandar dicari melalui Android, yang pada kebanyakan telefon bertanya kepada Google
• Sandaran awan sengaja dimatikan supaya tiada apa boleh disalin dari telefon anda

Jika anda tidak mahu berkongsi lokasi, taip nama bandar dan aplikasi berfungsi sama.

JUJUR TENTANG APA ADANYA

SajdaTime ialah pembantu, bukan pihak berkuasa agama. Telefon anda mengira waktu-waktu ini daripada kedudukan matahari menggunakan kaedah pengiraan yang diterbitkan. Waktu-waktu ini tidak dibekalkan oleh mana-mana masjid, ulama atau pihak berkuasa. Aplikasi ini ditulis oleh seorang dengan bantuan kecerdasan buatan dan boleh tersilap. Jika SajdaTime dan masjid anda berbeza, ikutlah masjid anda. Jika sesuatu waktu atau arah kelihatan tidak tepat, atau anda ragu-ragu, sila tanya mereka atau orang lain yang berkelayakan.

Waktu solat dikira menggunakan adhan-java oleh Batoul Apps, pustaka sumber terbuka, dan disemak terhadap jadual rujukan bebas sebelum setiap keluaran. Aplikasi ini diberikan percuma sebagaimana adanya, tanpa waranti dan tanpa janji ketepatan, jadi jika ketepatan penting bagi anda, jangan bergantung padanya semata-mata.

PERCUMA, DAN KEKAL PERCUMA

Tiada versi berbayar, tiada langganan dan tiada apa-apa yang dikunci. SajdaTime diberikan secara percuma sebagai sedekah jariah untuk umat.

Hanya satu perkara yang diminta sebagai balasan: tolong doakan saya, keluarga saya dan ibu bapa saya. Jazakallah khair.
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3955 / 4000`:

```
• Semasa Ramadan: akhir sahur dan waktu berbuka untuk lokasi anda, kiraan detik, tempoh puasa hari ini, jadual imsak penuh untuk dilihat atau disimpan sebagai PDF, dan peringatan sahur pilihan sebelum Subuh
```

---

## Urdu (ur)

Search phrases this listing targets: نماز کے اوقات · نماز کا وقت · قبلہ رخ · نماز کا وقت حنفی

**Title** `30 / 30`

```
SajdaTime: نماز کے اوقات، قبلہ
```

**Short description** `75 / 80`

```
آف لائن نماز کے اوقات اور قبلہ نما، سنی اور شیعہ دونوں کے لیے۔ اکاؤنٹ نہیں۔
```

Why this title: "نماز کے اوقات" is the exact top Urdu query (Google suggestions in Pakistan lead with it, and
Dawat-e-Islami's Urdu title is "نماز کا وقت"). The previous "اوقات نماز" is the formal form and is still in the body. The
short description keeps "آف لائن", "قبلہ نما" and "سنی اور شیعہ". "نماز کا وقت حنفی" is a real query, and "حنفی" is in
the school section. Right-to-left: paste as is, the Console handles direction.

**Full description, release block** `3495 / 4000`

```
SajdaTime نماز کے اوقات اور قبلہ نما کی ایپ ہے جو آف لائن کام کرتی ہے، آپ کے فون اور Wear OS گھڑی پر۔
یہ آپ کو بتاتی ہے کہ نماز کا وقت کب ہے اور کس سمت رخ کرنا ہے۔ بس یہی اس کا کام ہے، بغیر اشتہارات کے، بغیر اکاؤنٹ کے، اور آپ کا مقام کبھی وصول کیے بغیر۔

نماز کے اوقات آپ کے اپنے فون پر ہی شمار کیے جاتے ہیں، اس لیے یہ ایپ جہاز میں، تہہ خانے میں، یا بالکل سگنل کے بغیر بھی کام کرتی رہتی ہے۔

آپ کو کیا ملتا ہے

• پانچوں فرض نمازیں اور طلوعِ آفتاب، آپ کے مقام کے مطابق
• عام تاریخ کے ساتھ ہجری تاریخ (اسلامی کیلنڈر)
• اگلی نماز تک زندہ گنتی
• قبلہ نما جو مقناطیسی نہیں بلکہ حقیقی شمال کے مطابق درست کیا گیا ہے
• ہر نماز کے وقت اطلاع، چاہے ایپ بند ہو
• اختیاری الارم موڈ، آپ کے فون پر موجود کسی بھی ٹون یا اذان کے ساتھ، فجر کے لیے جگانے کو کافی بلند
• اطلاعات میں اختیاری خاموش نشان جو اگلی نماز دکھاتا ہے
• آج، اگلے سات دن، یا پورے مہینے کا قابلِ طباعت PDF نقشہ اوقات
• ہوم اسکرین کے دو ویجٹ: اگلی نماز الٹی گنتی کے ساتھ، اور آج کے تمام اوقات
• رمضان میں یہ سحری اور افطار کا نقشہ بھی ہے: فجر پر سحری ختم، مغرب پر افطار
• Wear OS ایپ اور واچ ٹائل جو فون کے ساتھ یا بغیر، خود مختار کام کرتی ہے
• روشن اور تاریک تھیم، فون کے مطابق یا خود منتخب
• اردو، انگریزی، ترکی اور انڈونیشی میں، ترتیبات سے منتخب کریں

آپ کے مسلک کے مطابق

سنی اور شیعہ دونوں کے اصول درست طور پر شامل ہیں، محض ضمنی طور پر نہیں۔

• سنی: حنفی، شافعی، مالکی اور حنبلی، ہر ایک کے لیے عصر کا درست اصول
• شیعہ: جعفری / اثنا عشری، بشمول مغرب کا درست اصول
• حسابی طریقے: مسلم ورلڈ لیگ، ISNA، ام القریٰ، مصری، کراچی، دبئی، کویت، قطر، سنگاپور، ترکی، مون سائٹنگ کمیٹی اور مزید
• طریقہ آپ کے انتخاب، سنی یا شیعہ، کے مطابق خود بخود منتخب ہوتا ہے (سنی کے لیے مسلم ورلڈ لیگ، شیعہ کے لیے جعفری)، اور آپ اسے بدل سکتے ہیں
• بلند عرض بلد کا اصول شمالی ممالک کے لیے جہاں گرمیوں میں سورج پوری طرح غروب نہیں ہوتا
• ام القریٰ طریقے کے ساتھ، رمضان میں اس کی عشاء کی ترمیم خود بخود لاگو ہوتی ہے

آپ کی رازداری اس کی قیمت نہیں

زیادہ تر مفت نماز ایپس اشتہارات سے چلتی ہیں، یعنی آپ کے ڈیٹا سے چلتی ہیں۔ یہ ایپ نہیں۔

• کبھی کوئی اشتہار نہیں
• نہ اکاؤنٹ، نہ سائن اِن، نہ ای میل پتہ
• استعمال کی اختیاری گنتی، جس پر آپ کا اختیار سیٹنگز میں ہے۔ کوئی کریش رپورٹنگ نہیں
• صرف تخمینی مقام، وہ بھی جب ایپ کھلی ہو، پس منظر میں کبھی نہیں
• اوقات آپ کے فون پر نکالے جاتے ہیں اور ہم آپ کا مقام کبھی وصول نہیں کرتے۔ شہر کا نام اینڈرائیڈ سے معلوم کیا جاتا ہے، جو زیادہ تر فونز پر گوگل سے پوچھتا ہے
• کلاؤڈ بیک اپ جان بوجھ کر بند ہے تاکہ آپ کے فون سے کچھ نقل نہ ہو سکے

اگر آپ اپنا مقام بالکل بھی نہیں بتانا چاہتے تو شہر کا نام لکھ دیں، ایپ بالکل ویسے ہی کام کرے گی۔

جو ہے، سچ ہے

SajdaTime ایک مددگار ہے، دینی مرجع نہیں۔ آپ کا فون یہ اوقات سورج کی پوزیشن سے، شائع شدہ حسابی طریقوں کے ذریعے نکالتا ہے۔ یہ کسی مسجد، عالم یا اتھارٹی کی طرف سے فراہم نہیں کیے گئے۔ یہ ایپ ایک شخص نے مصنوعی ذہانت کی مدد سے بنائی ہے اور اس سے غلطی ہو سکتی ہے۔ جہاں SajdaTime اور آپ کی مسجد میں اختلاف ہو، وہاں اپنی مسجد کی پیروی کریں۔ اگر کوئی وقت یا سمت درست نہ لگے، یا آپ کو یقین نہ ہو، تو براہِ کرم ان سے یا کسی اور اہل شخص سے پوچھ لیں۔

نماز کے اوقات Batoul Apps کی اوپن سورس لائبریری adhan-java سے شمار ہوتے ہیں اور ہر اجرا سے پہلے آزاد حوالہ جاتی نقشوں سے جانچے جاتے ہیں۔ پھر بھی یہ ایپ مفت ہے اور جیسی ہے ویسی ہی دی جا رہی ہے، کسی ضمانت اور درستگی کے کسی وعدے کے بغیر، اس لیے جہاں بالکل درست ہونا آپ کے لیے اہم ہو، وہاں صرف اسی پر بھروسہ نہ کریں۔

مفت، اور مفت ہی رہے گی

نہ کوئی ادائیگی، نہ سبسکرپشن، نہ کچھ بند۔ SajdaTime امت کے لیے صدقہ جاریہ کے طور پر مفت پیش کی گئی ہے۔

بدلے میں بس ایک گزارش ہے: مجھے، میرے گھر والوں اور میرے والدین کو اپنی دعاؤں میں یاد رکھیں۔ جزاک اللہ خیر۔
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3619 / 4000`:

```
• رمضان میں: آپ کے مقام کے لیے سحری کا اختتام اور افطار، الٹی گنتی، آج کے روزے کا دورانیہ، کل کے اوقات، دیکھنے یا PDF میں محفوظ کرنے کے لیے رمضان کا پورا نقشہ، اور فجر سے پہلے سحری کی اختیاری یاددہانی
```

---

## Bengali (bn-BD)

Search phrases this listing targets: নামাজের সময়সূচি · নামাজের সময় · কিবলা কম্পাস

**Title** `27 / 30`

```
SajdaTime: নামাজের সময়সূচি
```

**Short description** `77 / 80`

```
অফলাইন নামাজের সময় ও কিবলা কম্পাস, সুন্নি ও শিয়ার জন্য। অ্যাকাউন্ট লাগে না।
```

Why this title: "নামাজের সময়সূচি" (timetable) is the number one Bengali suggestion and the word in the top two
Play results ("Ibadah - নামাজের সময়সূচি", "নামাজের সময়সূচি বাংলাদেশ"). "কিবলা" moved to the short description, where
"কিবলা কম্পাস" is the top Bengali Qibla suggestion.

**Full description, release block** `3636 / 4000`

```
SajdaTime একটি নামাজের সময়সূচি ও কিবলা কম্পাস অ্যাপ, যা অফলাইনে চলে, আপনার ফোনে ও Wear OS ঘড়িতে।
এটি আপনাকে জানায় কখন নামাজের সময় এবং কোন দিকে মুখ করতে হবে। এটুকুই এর কাজ, কোনও বিজ্ঞাপন ছাড়া, কোনও অ্যাকাউন্ট ছাড়া, এবং আপনার অবস্থান কখনও না পেয়ে।

নামাজের সময় আপনার নিজের ফোনেই গণনা করা হয়, তাই অ্যাপটি বিমানে, বেসমেন্টে, বা একেবারে নেটওয়ার্ক ছাড়াও কাজ করে।

আপনি যা পাবেন

• পাঁচ ওয়াক্ত নামাজ ও সূর্যোদয়, আপনার অবস্থান অনুযায়ী গণনা করা
• সাধারণ তারিখের পাশে হিজরি তারিখ (ইসলামি ক্যালেন্ডার)
• পরবর্তী নামাজ পর্যন্ত সরাসরি ক্ষণগণনা
• কিবলা কম্পাস, চৌম্বক উত্তর নয়, প্রকৃত উত্তর অনুযায়ী সংশোধিত
• প্রতি ওয়াক্তে বিজ্ঞপ্তি, অ্যাপ বন্ধ থাকলেও
• ঐচ্ছিক অ্যালার্ম মোড, আপনার ফোনে থাকা যেকোনও সুর বা আজানে, ফজরে জাগানোর মতো জোরালো
• ঐচ্ছিক নীরব ব্যাজ যা বিজ্ঞপ্তি প্যানেলে পরবর্তী নামাজ দেখায়
• আজ, আগামী সাত দিন বা পুরো মাসের মুদ্রণযোগ্য PDF সময়সূচি
• হোম স্ক্রিনের দুটি উইজেট: ক্ষণগণনাসহ পরবর্তী নামাজ, আর আজকের সব সময়
• রমজানে এটি সাহরি ও ইফতারের সময়সূচিও: ফজরে সাহরি শেষ, মাগরিবে ইফতার
• Wear OS অ্যাপ ও ঘড়ির টাইল, ফোন থাকুক বা না থাকুক নিজেই চলে
• উজ্জ্বল ও অন্ধকার থিম, ফোন অনুযায়ী বা নিজে বেছে নেওয়া
• ইংরেজি, উর্দু, তুর্কি ও ইন্দোনেশীয় ভাষায়, সেটিংস থেকে বেছে নেওয়া যায়

আপনার মাযহাব অনুযায়ী

সুন্নি ও শিয়া দুই রীতিই সঠিকভাবে সমর্থিত, নামমাত্র নয়।

• সুন্নি: হানাফি, শাফিয়ি, মালিকি ও হাম্বলি, প্রত্যেকের জন্য সঠিক আসরের নিয়ম
• শিয়া: জাফরি / ইসনা আশারি, সঠিক মাগরিবের নিয়মসহ
• গণনা পদ্ধতি: মুসলিম ওয়ার্ল্ড লিগ, ISNA, উম্মুল কুরা, মিশরীয়, করাচি, দুবাই, কুয়েত, কাতার, সিঙ্গাপুর, তুরস্ক, মুনসাইটিং কমিটি এবং আরও
• পদ্ধতি আপনার পছন্দ, সুন্নি বা শিয়া, অনুযায়ী স্বয়ংক্রিয়ভাবে নির্বাচিত হয় (সুন্নির জন্য মুসলিম ওয়ার্ল্ড লিগ, শিয়ার জন্য জাফরি), এবং আপনি বদলাতে পারেন
• উচ্চ অক্ষাংশের নিয়ম, উত্তরের দেশগুলির জন্য যেখানে গ্রীষ্মে সূর্য পুরোপুরি অস্ত যায় না
• উম্মুল কুরা পদ্ধতিতে এর রমজানের ইশার সমন্বয় স্বয়ংক্রিয়ভাবে প্রযোজ্য হয়

আপনার গোপনীয়তাই এর মূল্য নয়

বেশিরভাগ বিনামূল্যের নামাজ অ্যাপ বিজ্ঞাপনে চলে, অর্থাৎ আপনার তথ্যে চলে। এটি নয়।

• কখনও কোনও বিজ্ঞাপন নয়
• কোনও অ্যাকাউন্ট নেই, সাইন-ইন নেই, ইমেল ঠিকানা নেই
• ঐচ্ছিক ব্যবহারের গণনা, যা আপনি সেটিংসে নিয়ন্ত্রণ করেন। ক্র্যাশ রিপোর্ট নেই
• কেবল আনুমানিক অবস্থান, অ্যাপ খোলা থাকলে পড়া হয়, কখনও পটভূমিতে নয়
• সময় আপনার ফোনেই হিসাব করা হয় এবং আমরা আপনার অবস্থান কখনও পাই না। শহরের নাম অ্যান্ড্রয়েডের মাধ্যমে খোঁজা হয়, যা বেশিরভাগ ফোনে গুগলকে জিজ্ঞাসা করে
• ক্লাউড ব্যাকআপ ইচ্ছাকৃতভাবে বন্ধ, যাতে ফোন থেকে কিছু অনুলিপি করা না যায়

আপনি যদি অবস্থান একেবারেই ভাগ করতে না চান, শহরের নাম লিখে দিন, অ্যাপ ঠিক একইভাবে কাজ করবে।

যা, তা নিয়ে সৎ

SajdaTime একটি সহায়ক, ধর্মীয় কর্তৃপক্ষ নয়। আপনার ফোন এই সময়গুলো সূর্যের অবস্থান থেকে, প্রকাশিত গণনা পদ্ধতি ব্যবহার করে হিসাব করে। এগুলো কোনও মসজিদ, আলেম বা কর্তৃপক্ষের দেওয়া নয়। অ্যাপটি একজন মানুষ কৃত্রিম বুদ্ধিমত্তার সহায়তায় লিখেছেন এবং এতে ভুল হতে পারে। SajdaTime ও আপনার মসজিদের মধ্যে অমিল হলে আপনার মসজিদের অনুসরণ করুন। কোনও সময় বা দিক ভুল মনে হলে, বা আপনি নিশ্চিত না হলে, অনুগ্রহ করে তাঁদের কাছে অথবা অন্য কোনও যোগ্য ব্যক্তির কাছে জেনে নিন।

নামাজের সময় Batoul Apps-এর adhan-java দিয়ে গণনা করা হয়, যা একটি বহুল ব্যবহৃত ওপেন সোর্স লাইব্রেরি, এবং প্রতিটি প্রকাশের আগে স্বাধীন রেফারেন্স সময়সূচির সঙ্গে মিলিয়ে দেখা হয়। তবুও অ্যাপটি বিনামূল্যে ও যেমন আছে তেমনভাবে দেওয়া, কোনও ওয়ারেন্টি বা নির্ভুলতার প্রতিশ্রুতি ছাড়া, তাই নির্ভুলতা যেখানে আপনার কাছে গুরুত্বপূর্ণ, সেখানে শুধু এর ওপর নির্ভর করবেন না।

বিনামূল্যে, এবং বিনামূল্যেই থাকবে

কোনও অর্থপ্রদান নেই, সাবস্ক্রিপশন নেই, কিছুই আটকানো নেই। SajdaTime উম্মাহর জন্য সদকায়ে জারিয়া হিসেবে বিনামূল্যে দেওয়া হয়েছে।

বিনিময়ে শুধু একটি অনুরোধ: আমাকে, আমার পরিবারকে ও আমার বাবা-মাকে আপনার দোয়ায় রাখবেন। জাযাকাল্লাহু খাইরান।
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3765 / 4000`:

```
• রমজানে: আপনার অবস্থানের জন্য সাহরির শেষ সময় ও ইফতার, ক্ষণগণনা, আজকের রোজার দৈর্ঘ্য, আগামীকালের সময়, দেখার বা PDF হিসেবে সংরক্ষণের জন্য পূর্ণ রমজান সময়সূচি, এবং ফজরের আগে ঐচ্ছিক সাহরির অনুস্মারক
```

---

## Arabic (ar)

Search phrases this listing targets: مواقيت الصلاة · اوقات الصلاة · اتجاه القبلة · تطبيق مواقيت الصلاة بدون نت

**Title** `30 / 30`

```
SajdaTime: مواقيت الصلاة، قبلة
```

**Short description** `73 / 80`

```
أوقات الصلاة واتجاه القبلة دون إنترنت، للسنة والشيعة. بلا حساب ولا تسجيل.
```

Why this title: "مواقيت الصلاة" is the Saudi and Gulf phrase, "أوقات الصلاة" the Egyptian one. The title carries
"مواقيت" and the short description carries "أوقات", so both are indexed. "اتجاه القبلة" is the Arabic Qibla query (all
twelve top results for it in Egypt use those two words). "مجاني" and "بلا إعلانات" came out of the short description:
"مجاني" is a price word. "دون إنترنت" matches the real query "تطبيق مواقيت الصلاة بدون نت". The Ramadan line uses
"إمساكية", the everyday word.

**Full description, release block** `3084 / 4000`

```
SajdaTime تطبيق لمواقيت الصلاة واتجاه القبلة يعمل دون إنترنت، على هاتفك وعلى ساعة Wear OS.
يخبرك بموعد الصلاة وباتجاه القبلة. هذا كل ما يفعله، بلا إعلانات، وبلا حساب، ودون أن نستلم موقعك أبدًا.

تُحسب أوقات الصلاة على هاتفك نفسه، لذا يظل التطبيق يعمل في الطائرة، أو في قبو، أو دون أي تغطية إطلاقًا.

ما الذي تحصل عليه

• الصلوات الخمس مع الشروق، محسوبة لمكانك أنت
• التاريخ الهجري إلى جانب التاريخ الميلادي
• عدّ تنازلي مباشر حتى الصلاة التالية
• بوصلة قبلة مصحّحة إلى الشمال الحقيقي لا الشمال المغناطيسي
• إشعارات عند كل صلاة، حتى والتطبيق مغلق
• وضع منبّه اختياري بأي نغمة أو أذان موجود على هاتفك، عالٍ بما يكفي لإيقاظك للفجر
• شارة هادئة اختيارية في لوحة الإشعارات تُظهر الصلاة التالية
• جدول PDF قابل للطباعة لليوم، أو للأيام السبعة القادمة، أو للشهر كاملًا
• ويدجتان على الشاشة الرئيسية: الصلاة التالية مع عدّ تنازلي، وجميع أوقات اليوم
• في رمضان يصبح إمساكية أيضًا: الفجر نهاية السحور، والمغرب موعد الإفطار
• تطبيق Wear OS وبطاقة للساعة يعملان بشكل مستقل، مع الهاتف أو بدونه
• مظهر فاتح وداكن، يتبع هاتفك أو تختاره بنفسك
• بالإنجليزية والأردية والتركية والإندونيسية، وتختار منها من الإعدادات

وفق مذهبك

يُدعم المذهبان السنّي والشيعي دعمًا صحيحًا، لا على سبيل الإضافة.

• السنّة: الحنفي والشافعي والمالكي والحنبلي، مع قاعدة العصر الصحيحة لكل منها
• الشيعة: الجعفري / الإثنا عشري، بما في ذلك قاعدة المغرب الصحيحة
• طرق الحساب: رابطة العالم الإسلامي، ISNA، أم القرى، الهيئة المصرية، كراتشي، دبي، الكويت، قطر، سنغافورة، تركيا، لجنة رؤية الهلال وغيرها
• تُختار الطريقة تلقائيًا بحسب اختيارك، سنّي أو شيعي (رابطة العالم الإسلامي للسنّة، الجعفري للشيعة)، ويمكنك تغييرها
• قاعدة خطوط العرض العالية للبلدان الشمالية حيث لا تغيب الشمس تمامًا في الصيف
• مع طريقة أم القرى، يُطبَّق تعديل العشاء في رمضان تلقائيًا

خصوصيتك ليست هي الثمن

معظم تطبيقات الصلاة المجانية تموّلها الإعلانات، أي تموّلها بياناتك. هذا التطبيق لا.

• لا إعلانات، أبدًا
• لا حسابات، ولا تسجيل دخول، ولا عنوان بريد
• عدّ اختياري للاستخدام تتحكم به من الإعدادات. لا تقارير أعطال
• موقع تقريبي فقط، يُقرأ والتطبيق مفتوح، ولا يُقرأ في الخلفية أبدًا
• تُحسب الأوقات على هاتفك ولا نستلم موقعك أبدًا. يُجلب اسم مدينتك عبر أندرويد، وهو يسأل غوغل في معظم الهواتف
• النسخ الاحتياطي السحابي معطّل عمدًا حتى لا يُنسخ شيء من هاتفك

وإن كنت تفضّل ألا تشارك موقعك إطلاقًا، فاكتب اسم مدينتك ويعمل التطبيق بالطريقة نفسها.

صريح فيما هو عليه

SajdaTime أداة مساعدة، وليس مرجعًا شرعيًا. يحسب هاتفك هذه الأوقات من موضع الشمس باستخدام طرق حساب منشورة، وهي ليست صادرة عن أي مسجد أو عالم أو جهة. كتب التطبيق شخص واحد بمساعدة الذكاء الاصطناعي، وقد يخطئ. إذا اختلف SajdaTime مع مسجدك فاتبع مسجدك. وإن بدا لك وقت أو اتجاه غير صحيح، أو لم تكن متأكدًا، فالرجاء سؤال مسجدك أو أي شخص مؤهل.

تُحسب أوقات الصلاة باستخدام مكتبة adhan-java من Batoul Apps، وهي مكتبة مفتوحة المصدر واسعة الاستخدام، وتُراجَع مقابل جداول مرجعية مستقلة قبل كل إصدار. ومع ذلك فالتطبيق مقدَّم مجانًا وكما هو، دون أي ضمان ودون وعد بالدقة، فحيث تهمّك الدقة، فلا تعتمد عليه وحده.

مجاني، وسيبقى مجانيًا

لا نسخة مدفوعة، ولا اشتراك، ولا شيء محجوب. يُقدَّم SajdaTime مجانًا صدقةً جاريةً للأمة.

لا أطلب في المقابل سوى شيء واحد: أن تذكرني وأهلي ووالديّ في دعائك. جزاكم الله خيرًا.
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3177 / 4000`:

```
• في رمضان: انتهاء السحور وموعد الإفطار لموقعك، وعدّ تنازلي، ومدة صيام اليوم، وأوقات الغد، وإمساكية كاملة للعرض أو الحفظ بصيغة PDF، وتذكير اختياري بالسحور قبل الفجر
```

---

## Turkish (tr-TR)

Search phrases this listing targets: namaz vakitleri · ezan vakti · kıble · namaz uygulaması internetsiz · imsakiye

**Title** `26 / 30`

```
SajdaTime: Namaz Vakitleri
```

**Short description** `76 / 80`

```
İnternetsiz namaz vakitleri ve kıble pusulası, Sünni ve Şii için. Hesap yok.
```

Why this title: unchanged, "namaz vakitleri" is the exact top Turkish query and nine of the twelve top Play
results carry those two words. The short description now says "İnternetsiz" rather than "Çevrimdışı" because
"namaz uygulaması internetsiz" is what people type (Google suggestions, Turkey). "Reklamsız" is a real query too
("reklamsız namaz vakitleri uygulaması"), and one competitor even has it in its title, but it is a promotion word under
the metadata policy, so it lives in the body ("Asla reklam yok"), not the short description. "İmsakiye" is the Turkish
Ramadan word and is used in both Ramadan lines.

**Full description, release block** `3769 / 4000`

```
SajdaTime, telefonunuzda ve Wear OS saatinizde internetsiz çalışan bir namaz vakitleri ve kıble pusulası uygulamasıdır.
Size namaz vaktinin ne zaman girdiğini ve hangi yöne döneceğinizi söyler. Yaptığı tek şey budur. Reklamsız, hesapsız ve konumunuzu biz hiç almadan.

Namaz vakitleri doğrudan telefonunuzda hesaplanır, bu yüzden uygulama uçakta, bodrumda ya da hiç sinyal yokken bile çalışmaya devam eder.

NELER SUNAR

• Beş vakit namaz ve güneşin doğuşu, bulunduğunuz yere göre hesaplanır
• Miladi tarihin yanında hicri tarih (dini günler takvimi)
• Bir sonraki namaza canlı geri sayım
• Manyetik kuzeye değil, gerçek kuzeye göre düzeltilmiş kıble pusulası
• Her namaz vaktinde bildirim, uygulama kapalıyken bile
• Telefonunuzdaki herhangi bir ses ya da ezan kaydıyla isteğe bağlı alarm modu, sabah namazına kaldıracak kadar yüksek
• Bildirim panelinde bir sonraki namazı gösteren isteğe bağlı sessiz rozet
• Bugün, önümüzdeki yedi gün veya tüm ay için yazdırılabilir PDF vakit cetveli
• İki ana ekran widget'ı: geri sayımlı sonraki namaz ve bugünün tüm vakitleri
• Ramazan'da imsakiye olarak da kullanılır: sabah namazı sahuru bitirir, akşam namazı iftarı açar
• Telefonla ya da telefonsuz kendi başına çalışan Wear OS uygulaması ve saat kartı
• Açık ve koyu tema, telefonu izler ya da elle seçilir
• Türkçe, İngilizce, Urduca ve Endonezce, Ayarlar'dan seçilir

MEZHEBİNİZE GÖRE

Sünni ve Şii usulleri sonradan eklenmiş gibi değil, gerçekten doğru şekilde desteklenir.

• Sünni: Hanefi, Şafii, Maliki ve Hanbeli, her biri için doğru ikindi kuralıyla
• Şii: Caferi / İsna Aşeri, doğru akşam kuralı dahil
• Hesaplama yöntemleri: Müslüman Dünya Birliği, ISNA, Ümmü'l-Kura, Mısır, Karaçi, Dubai, Kuveyt, Katar, Singapur, Türkiye, Moonsighting Committee ve daha fazlası
• Yöntem, seçtiğiniz mezhebe göre otomatik belirlenir (Sünni için Müslüman Dünya Birliği, Şii için Caferi) ve dilerseniz değiştirebilirsiniz
• Yazın güneşin tam batmadığı kuzey ülkeleri için yüksek enlem kuralı
• Ümmü'l-Kura yöntemiyle Ramazan yatsı düzeltmesi otomatik uygulanır

BEDELİ MAHREMİYETİNİZ DEĞİL

Ücretsiz namaz uygulamalarının çoğu reklamla, yani sizin verinizle finanse edilir. Bu uygulama değil.

• Asla reklam yok
• Hesap yok, giriş yok, e-posta adresi yok
• Ayarlardan kontrol ettiğiniz isteğe bağlı kullanım sayıları. Çökme raporu yok
• Yalnızca yaklaşık konum, uygulama açıkken okunur, arka planda asla
• Vakitler telefonunuzda hesaplanır ve konumunuzu biz hiç almayız. Şehir adı Android üzerinden bulunur, bu da çoğu telefonda Google’a sorar
• Bulut yedeklemesi bilerek kapatılmıştır, telefonunuzdan hiçbir şey kopyalanamaz

Konumunuzu hiç paylaşmak istemiyorsanız şehir adını yazmanız yeterli. Uygulama tamamen aynı şekilde çalışır.

NE OLDUĞU KONUSUNDA DÜRÜST

SajdaTime bir yardımcıdır, dinî bir merci değildir. Telefonunuz bu vakitleri güneşin konumundan, yayımlanmış hesaplama yöntemleriyle hesaplar. Hiçbir cami, âlim ya da makam tarafından verilmiş değildir. Uygulama tek kişi tarafından yapay zekâ desteğiyle yazılmıştır ve hata yapabilir. SajdaTime ile caminiz arasında fark varsa caminize uyun. Bir vakit veya yön size yanlış görünürse ya da emin değilseniz lütfen onlara veya ehil birine danışın.

Namaz vakitleri Batoul Apps'in açık kaynaklı adhan-java kütüphanesiyle hesaplanır ve her sürümden önce bağımsız referans cetvelleriyle karşılaştırılır. Yine de uygulama ücretsiz ve olduğu gibi sunulur, hiçbir garanti ve doğruluk vaadi yoktur. Kesinliğin sizin için önemli olduğu yerde lütfen yalnızca buna güvenmeyin.

ÜCRETSİZ VE ÜCRETSİZ KALACAK

Ücretli sürüm, abonelik ya da kilitli özellik yoktur. SajdaTime, ümmet için sadaka-i cariye olarak karşılıksız sunulmaktadır.

Karşılığında istenen tek şey: beni, ailemi ve anne babamı dualarınızda anın. Allah razı olsun.
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3892 / 4000`:

```
• Ramazan'da: bulunduğunuz yer için imsak ve iftar, geri sayım, bugünkü orucun süresi, yarının vakitleri, görüntülenecek veya PDF olarak kaydedilecek tam imsakiye ve sabah namazından önce isteğe bağlı sahur hatırlatıcısı
```

---

## French (fr-FR)

Search phrases this listing targets: horaires de prière · heure de prière · qibla · application prière islam sans pub

**Title** `29 / 30`

```
SajdaTime: Horaires de prière
```

**Short description** `78 / 80`

```
Heures de prière hors ligne et boussole Qibla, sunnite et chiite. Sans compte.
```

Why this title: "horaires de prière" and "heures de prière" are both strong (MAWAQIT, Salatuk and Kodelokus
use "horaires", ZeeDev uses "heure"). The title takes "Horaires de prière" and the short description "Heures de prière",
so both forms are indexed. "Sans pub" came out of the short description. The Umm al-Qura line and the long method list
were shortened for room. "Application prière islam sans pub" and "fiable" are real French queries, which the privacy
and HONEST sections answer in the body.

**Full description, release block** `3897 / 4000`

```
SajdaTime est une application d'horaires de prière et de boussole Qibla qui fonctionne hors ligne, sur votre téléphone et votre montre Wear OS.
Elle vous indique quand prier et dans quelle direction vous tourner. C'est tout ce qu'elle fait, sans publicité, sans compte, et sans jamais recevoir votre position.

Les heures de prière sont calculées sur votre propre téléphone : l'application continue donc de fonctionner en avion, dans un sous-sol, ou sans aucun réseau.

CE QUE VOUS OBTENEZ

• Les cinq prières quotidiennes et le lever du soleil, calculés pour votre position
• La date hégirienne (calendrier islamique) à côté de la date ordinaire
• Un compte à rebours en direct jusqu'à la prochaine prière
• Une boussole Qibla corrigée vers le nord géographique, et non le nord magnétique
• Des notifications à chaque heure de prière, même application fermée
• Un mode réveil facultatif avec une sonnerie ou un adhan de votre téléphone, assez fort pour le Fajr
• Un horaire PDF pour aujourd'hui, les sept prochains jours ou le mois entier
• Deux widgets d'accueil : prochaine prière avec compte à rebours, et heures du jour
• Pendant le Ramadan, elle sert aussi d'horaire de suhoor et d'iftar : le Fajr clôt le suhoor, le Maghrib ouvre le jeûne
• Une appli Wear OS et une tuile de montre autonomes
• En anglais, ourdou, turc et indonésien, au choix dans les Réglages

SELON VOTRE ÉCOLE JURIDIQUE

Les conventions sunnites et chiites sont toutes deux correctement prises en charge.

• Sunnite : hanafite, chaféite, malikite et hanbalite, avec la règle du Asr propre à chacune
• Chiite : jafarite / duodécimain, y compris la règle correcte du Maghrib
• Méthodes de calcul : Ligue islamique mondiale, ISNA, Oumm al-Qura, Égypte, Karachi, Moonsighting Committee et d'autres
• La méthode est choisie automatiquement selon votre école (Ligue islamique mondiale pour les sunnites, Jafari pour les chiites), et reste modifiable

VOTRE VIE PRIVÉE N'EST PAS LE PRIX À PAYER

La plupart des applications de prière gratuites vivent de la publicité, donc de vos données. Pas celle-ci.

• Aucune publicité, jamais
• Aucun compte, aucune connexion, aucun e-mail
• Compteurs d'usage facultatifs que vous contrôlez dans les Réglages. Aucun rapport d'erreur
• Position approximative uniquement, lue application ouverte, jamais en arrière-plan
• Heures calculées sur votre téléphone : nous ne recevons jamais votre position. Le nom de la ville vient d'Android, qui interroge Google sur la plupart des téléphones
• Sauvegarde cloud désactivée : rien ne peut être copié depuis votre téléphone

Si vous préférez ne pas partager votre position, saisissez un nom de ville : l'application fonctionne pareil.

HONNÊTE SUR CE QU'ELLE EST

SajdaTime est une aide, pas une autorité religieuse. Votre téléphone calcule ces heures à partir de la position du soleil, selon des méthodes de calcul publiées. Elles ne sont fournies par aucune mosquée, aucun savant ni aucune autorité. L'application a été écrite par une seule personne, avec l'aide de l'intelligence artificielle, et elle peut se tromper. Quand SajdaTime et votre mosquée ne sont pas d'accord, suivez votre mosquée. Si une heure ou une direction vous semble inexacte, ou si vous avez un doute, demandez à votre mosquée ou à une personne qualifiée.

Les heures de prière sont calculées avec adhan-java de Batoul Apps, une bibliothèque open source, et comparées à des horaires de référence indépendants avant chaque version. L'application est offerte gratuitement en l'état, sans garantie ni promesse d'exactitude. Là où l'exactitude compte pour vous, ne vous y fiez pas seul.

GRATUIT, ET IL LE RESTERA

Pas de version payante, pas d'abonnement, rien de verrouillé. SajdaTime est offert gratuitement comme une aumône continue pour la Oumma.

Une seule chose est demandée en retour : pensez à moi, à ma famille et à mes parents dans vos invocations. Jazakallah khayr.
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3954 / 4000`:

```
• Pendant le Ramadan : fin du suhoor et iftar pour votre position, compte à rebours, durée du jeûne, horaire complet du Ramadan en PDF, rappel facultatif du suhoor avant le Fajr
```

---

## Hindi (hi-IN)

Search phrases this listing targets: नमाज़ का समय · नमाज का टाइम · क़िबला · नमाज का टाइम टेबल

**Title** `23 / 30`

```
SajdaTime: नमाज़ का समय
```

**Short description** `76 / 80`

```
ऑफ़लाइन नमाज़ का समय और क़िबला कम्पास, सुन्नी और शिया के लिए। कोई खाता नहीं।
```

Why this title: unchanged. "नमाज़ का समय" is the exact top Hindi query. "नमाज का टाइम" (the other common
spelling) now appears in line three of the body. "क़िबला कम्पास" is in the short description. "कोई विज्ञापन" came out of
the short description.

**Full description, release block** `3718 / 4000`

```
SajdaTime नमाज़ का समय और क़िबला कम्पास बताने वाला ऐप है, जो ऑफ़लाइन चलता है, आपके फ़ोन और Wear OS घड़ी पर।
यह आपको बताता है कि नमाज़ का वक़्त कब है और किस दिशा में मुँह करना है। बस इतना ही इसका काम है, बिना विज्ञापन, बिना खाते, और आपकी लोकेशन कभी प्राप्त किए बिना।

नमाज़ का टाइम आपके अपने फ़ोन पर ही निकाला जाता है, इसलिए यह ऐप हवाई जहाज़ में, तहख़ाने में, या बिल्कुल सिग्नल के बिना भी काम करता रहता है।

आपको क्या मिलता है

• पाँचों वक़्त की नमाज़ें और सूर्योदय, आपकी जगह के हिसाब से
• सामान्य तारीख़ के साथ हिजरी तारीख़ (इस्लामी कैलेंडर)
• अगली नमाज़ तक चलती हुई उलटी गिनती
• क़िबला कम्पास, जो चुम्बकीय नहीं बल्कि वास्तविक उत्तर के अनुसार सही किया गया है
• हर नमाज़ के समय सूचना, ऐप बंद होने पर भी
• वैकल्पिक अलार्म मोड, आपके फ़ोन पर मौजूद किसी भी आवाज़ या अज़ान के साथ, फ़ज्र के लिए जगाने भर तेज़
• सूचना पटल पर वैकल्पिक शांत बैज जो अगली नमाज़ दिखाता है
• आज, अगले सात दिन या पूरे महीने की छपने योग्य PDF समय-सारणी
• होम स्क्रीन के दो विजेट: उलटी गिनती के साथ अगली नमाज़, और आज के सभी समय
• रमज़ान में यह सहरी और इफ़्तार का टाइम टेबल भी है: फ़ज्र पर सहरी ख़त्म, मग़रिब पर इफ़्तार
• Wear OS ऐप और वॉच टाइल, जो फ़ोन के साथ या बिना, अपने आप काम करती है
• उजाला और अँधेरा थीम, फ़ोन के अनुसार या अपनी पसंद से
• अंग्रेज़ी, उर्दू, तुर्की और इंडोनेशियाई में, सेटिंग्स से चुनें

आपके मसलक के अनुसार

सुन्नी और शिया दोनों की रीतियाँ ठीक तरह से समर्थित हैं, ऊपरी तौर पर नहीं।

• सुन्नी: हनफ़ी, शाफ़ई, मालिकी और हंबली, हर एक के लिए सही अस्र नियम
• शिया: जाफ़री / इसना अशरी, सही मग़रिब नियम सहित
• गणना विधियाँ: मुस्लिम वर्ल्ड लीग, ISNA, उम्म अल-क़ुरा, मिस्री, कराची, दुबई, कुवैत, क़तर, सिंगापुर, तुर्की, मूनसाइटिंग कमेटी और अन्य
• विधि आपकी पसंद, सुन्नी या शिया, के अनुसार अपने आप चुनी जाती है (सुन्नी के लिए मुस्लिम वर्ल्ड लीग, शिया के लिए जाफ़री), और आप उसे बदल सकते हैं
• उच्च अक्षांश नियम, उत्तरी देशों के लिए जहाँ गर्मियों में सूरज पूरी तरह नहीं डूबता
• उम्म अल-क़ुरा विधि के साथ, रमज़ान में उसका इशा समायोजन अपने आप लागू होता है

आपकी निजता इसकी क़ीमत नहीं है

ज़्यादातर मुफ़्त नमाज़ ऐप विज्ञापन से चलते हैं, यानी आपके डेटा से चलते हैं। यह नहीं।

• कभी कोई विज्ञापन नहीं
• कोई खाता नहीं, कोई साइन-इन नहीं, कोई ईमेल पता नहीं
• वैकल्पिक उपयोग गणना, जिसे आप सेटिंग्स में नियंत्रित करते हैं। कोई क्रैश रिपोर्ट नहीं
• केवल अनुमानित लोकेशन, वह भी ऐप खुले होने पर, पृष्ठभूमि में कभी नहीं
• समय आपके फ़ोन पर ही निकाले जाते हैं और हम आपकी लोकेशन कभी प्राप्त नहीं करते। शहर का नाम Android के ज़रिए मिलता है, जो ज़्यादातर फ़ोन पर Google से पूछता है
• क्लाउड बैकअप जानबूझकर बंद है, ताकि आपके फ़ोन से कुछ भी कॉपी न हो सके

अगर आप लोकेशन बिल्कुल साझा नहीं करना चाहते, तो शहर का नाम लिख दीजिए, ऐप बिल्कुल वैसे ही काम करेगा।

जो है, वही कहता है

SajdaTime एक सहायक है, कोई धार्मिक प्राधिकरण नहीं। आपका फ़ोन ये समय सूरज की स्थिति से, प्रकाशित गणना विधियों के आधार पर निकालता है। ये किसी मस्जिद, आलिम या किसी प्राधिकरण की ओर से नहीं दिए गए हैं। यह ऐप एक व्यक्ति ने कृत्रिम बुद्धिमत्ता की मदद से बनाया है और इससे ग़लती हो सकती है। जहाँ SajdaTime और आपकी मस्जिद में अंतर हो, वहाँ अपनी मस्जिद का अनुसरण करें। अगर कोई समय या दिशा ग़लत लगे, या आप निश्चित न हों, तो कृपया उनसे या किसी और योग्य व्यक्ति से पूछ लें।

नमाज़ के समय Batoul Apps की adhan-java लाइब्रेरी से निकाले जाते हैं, जो व्यापक रूप से इस्तेमाल होने वाली ओपन सोर्स लाइब्रेरी है, और हर रिलीज़ से पहले स्वतंत्र संदर्भ सारणियों से मिलाए जाते हैं। फिर भी यह ऐप मुफ़्त और जैसा है वैसा ही दिया जा रहा है, बिना किसी वारंटी और सटीकता के किसी वादे के, इसलिए जहाँ सटीकता आपके लिए ज़रूरी हो, वहाँ केवल इसी पर भरोसा न करें।

मुफ़्त, और मुफ़्त ही रहेगा

कोई सशुल्क संस्करण नहीं, कोई सदस्यता नहीं, कुछ भी बंद नहीं। SajdaTime उम्मत के लिए सदक़ा-ए-जारिया के तौर पर मुफ़्त दिया गया है।

बदले में बस एक गुज़ारिश है: मुझे, मेरे परिवार और मेरे माता-पिता को अपनी दुआओं में याद रखें। जज़ाकल्लाह ख़ैर।
```

**January swap.** Replace the Ramadan bullet with this line, and the whole text measures `3838 / 4000`:

```
• रमज़ान में: आपकी जगह के लिए सहरी का अंत और इफ़्तार, उलटी गिनती, आज के रोज़े की अवधि, कल के समय, देखने या PDF में सहेजने के लिए रमज़ान की पूरी समय-सारणी, और फ़ज्र से पहले सहरी की वैकल्पिक याद दिलाने वाली सूचना
```

---

## Adding these in Play Console

1. Grow, then Store presence, then Store listings, then Manage translations, then Add your own translation language.
2. Pick the locale, paste title, short description and full description from the blocks above.
3. Screenshots and the feature graphic carry over from the default listing. The feature graphic carries the English
   subtitle "Sunni & Shia · No accounts", which is acceptable for every language because it carries no price word.
4. Save, then run the promotability check (reload, search the page for "may not be promoted"). Do it once per language,
   because the Console checks each translation separately.
5. Add translations before submitting a release rather than after, so they ride the same review.
6. Do not accept Play's paid machine-translation offer. These are written.

Order of adding, if done one at a time: Indonesian, Urdu, Turkish, Arabic, Malay, Bengali, French, Hindi. That is the
order of likely payoff from keyword-evidence.md, weighted by Android share and the app's own in-app languages.
