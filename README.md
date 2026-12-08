# J2 WiFi Bridge

Samsung Galaxy J2 (SM-J200H, Android 5.1.1) Wi-Fi orqali internet olib, uni Hotspot bilan
boshqa qurilmaga uzata olishini tekshiruvchi ilova. Root kerak emas.

> Ilova repeater yaratmaydi va kafolatlamaydi — faqat qurilma imkoniyatini tekshiradi.
> Android 5.1.1 da Hotspot yoqilganda Wi-Fi ko'pincha uziladi.

## APK yuklab olish
**Releases** bo'limidan `J2-WiFi-Bridge.apk` ni yuklang.
J2 da: Sozlamalar → Xavfsizlik → **Noma'lum manbalar** ni yoqing, so'ng APK ni o'rnating.
Yangi versiyani o'rnatishdan oldin eskisini o'chiring (har bir debug build boshqa kalit bilan imzolanadi).

## Sinov tartibi
1. J2 ni Wi-Fi routerga ulang, Hotspot o'chiq bo'lsin.
2. Ilovada **Sinovni boshlash** ni bosing.
3. **Hotspot sozlamalari** orqali Hotspotni yoqing va ilovaga qayting.
4. 30 soniyadan so'ng natija chiqadi.
5. Ikkalasi faol bo'lsa: J2 da mobil internetni o'chirib, ikkinchi telefondan sinang.

## Xavfsizlik
Ilova Wi-Fi parolini so'ramaydi, saqlamaydi va sozlamalarni o'zgartirmaydi.
Internet tekshiruvi uchun faqat Google `generate_204` manziliga so'rov yuboradi.
