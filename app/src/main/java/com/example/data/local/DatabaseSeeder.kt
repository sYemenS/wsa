package com.example.data.local

import com.example.domain.model.Gender
import com.example.domain.model.PreferredGender
import java.security.MessageDigest

object DatabaseSeeder {

    const val CURRENT_USER_ID = "user_current_me"
    const val DEMO_EMAIL = "demo@wasl.app"
    const val DEMO_PASSWORD = "1234"

    const val DRAWABLE_LAYLA = "drawable:img_profile_layla_1796223682341"
    const val DRAWABLE_SARA = "drawable:img_profile_sara_1796223685285"
    const val DRAWABLE_OMAR = "drawable:img_profile_omar_1796223683300"
    const val DRAWABLE_TARIQ = "drawable:img_profile_tariq_1796223685267"
    const val DRAWABLE_SKYLINE = "drawable:img_lifestyle_skyline"
    const val DRAWABLE_COFFEE = "drawable:img_lifestyle_coffee"
    const val DRAWABLE_SUNSET = "drawable:img_lifestyle_sunset"

    fun hashPassword(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun seedIfNeeded(db: AppDatabase) {
        val userDao = db.userDao()
        if (userDao.countOtherUsers() > 0) return

        val now = System.currentTimeMillis()
        val minute = 60_000L
        val hour = 60 * minute

        // 1. Seed demo current user (starts signed out so user sees Auth & Quick Entry)
        if (userDao.getCurrentUser() == null) {
            userDao.insertUser(createDemoCurrentUser(loggedIn = false))
        }

        // 2. Seed rich Arabic community profiles (discovery deck + pairs + active chats)
        val communityUsers = listOf(
            // --- Discovery Deck Profiles ---
            UserEntity(
                id = "user_layla",
                name = "ليلى",
                age = 24,
                gender = Gender.FEMALE.code,
                bio = "مصممة جرافيك وعاشقة للبحر والقهوة المسائية. أحب الرسم، القراءة، واكتشاف المقاهي الهادئة.",
                city = "جدة",
                distanceKm = 4,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_LAYLA, DRAWABLE_SUNSET, DRAWABLE_COFFEE)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_sara",
                name = "سارة",
                age = 25,
                gender = Gender.FEMALE.code,
                bio = "مهندسة معمارية مهتمة بالفنون والتصوير والسفر. أؤمن بأن الحوار العميق يصنع أجمل الصداقات.",
                city = "الرياض",
                distanceKm = 7,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_SARA, DRAWABLE_COFFEE, DRAWABLE_SKYLINE)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_tariq",
                name = "طارق",
                age = 28,
                gender = Gender.MALE.code,
                bio = "رائد أعمال شغوف بالرياضة الصباحية والموسيقى الكلاسيكية. دائم البحث عن مغامرة جديدة.",
                city = "دبي",
                distanceKm = 12,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_TARIQ, DRAWABLE_SKYLINE, DRAWABLE_SUNSET)
                ),
                isOnline = false,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_noor",
                name = "نور",
                age = 23,
                gender = Gender.FEMALE.code,
                bio = "طبيبة امتياز، أعشق القراءة واليوغا والمشي على الكورنيش وقت الغروب.",
                city = "الدمام",
                distanceKm = 9,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_LAYLA, DRAWABLE_COFFEE, DRAWABLE_SUNSET)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_karim",
                name = "كريم",
                age = 29,
                gender = Gender.MALE.code,
                bio = "مصور ومخرج محتوى، أهوى الرحلات البرية وتجربة المطاعم العالمية.",
                city = "عمّان",
                distanceKm = 18,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_OMAR, DRAWABLE_SUNSET, DRAWABLE_SKYLINE)
                ),
                isOnline = true,
                hasLikedCurrentUser = false
            ),
            UserEntity(
                id = "user_reem",
                name = "ريم",
                age = 27,
                gender = Gender.FEMALE.code,
                bio = "كاتبة محتوى إبداعي ومحبة للسينما المستقلة والقهوة العربية.",
                city = "الرياض",
                distanceKm = 6,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_SARA, DRAWABLE_SUNSET, DRAWABLE_COFFEE)
                ),
                isOnline = false,
                hasLikedCurrentUser = true
            ),

            // --- Matched Unstarted Pairs ---
            UserEntity(
                id = "user_dana",
                name = "دانة",
                age = 25,
                gender = Gender.FEMALE.code,
                bio = "محللة بيانات وعاشقة لتنس البادل والقهوة الباردة. أستمتع بتجربة الأنشطة الجديدة في نهاية الأسبوع.",
                city = "الرياض",
                distanceKm = 5,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_SARA, DRAWABLE_SKYLINE, DRAWABLE_COFFEE)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_zaid",
                name = "زيد",
                age = 27,
                gender = Gender.MALE.code,
                bio = "مهندس طيران أحب الإبحار وتصوير النجوم في الصحراء.",
                city = "جدة",
                distanceKm = 11,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_TARIQ, DRAWABLE_COFFEE, DRAWABLE_SUNSET)
                ),
                isOnline = false,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_maya",
                name = "مايا",
                age = 24,
                gender = Gender.FEMALE.code,
                bio = "مصممة أزياء أستلهم أفكاري من السفر والموسيقى الشرقية الهادئة.",
                city = "الخبر",
                distanceKm = 14,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_LAYLA, DRAWABLE_SUNSET, DRAWABLE_SKYLINE)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),

            // --- Active Chat Partners ---
            UserEntity(
                id = "user_lina",
                name = "لينا",
                age = 26,
                gender = Gender.FEMALE.code,
                bio = "مصممة تجربة مستخدم ومغرمة بالسفر وتذوق القهوة المختصة.",
                city = "الرياض",
                distanceKm = 3,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_LAYLA, DRAWABLE_COFFEE, DRAWABLE_SKYLINE)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_rami",
                name = "رامي",
                age = 30,
                gender = Gender.MALE.code,
                bio = "موسيقي ومهندس صوت، أحب الأمسيات الهادئة والرياضة.",
                city = "دبي",
                distanceKm = 15,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_OMAR, DRAWABLE_SKYLINE, DRAWABLE_COFFEE)
                ),
                isOnline = true,
                hasLikedCurrentUser = true
            ),
            UserEntity(
                id = "user_hana",
                name = "هنا",
                age = 24,
                gender = Gender.FEMALE.code,
                bio = "محبة للقراءة والكتابة الإبداعية، أستمتع بالمحادثات اللطيفة.",
                city = "جدة",
                distanceKm = 8,
                photosSerialized = UserEntity.serializePhotos(
                    listOf(DRAWABLE_SARA, DRAWABLE_SUNSET, DRAWABLE_COFFEE)
                ),
                isOnline = false,
                hasLikedCurrentUser = true
            )
        )
        userDao.insertUsers(communityUsers)

        seedDefaultMatchesAndChats(db, now, minute, hour)
    }

    suspend fun seedDefaultMatchesAndChats(
        db: AppDatabase,
        now: Long = System.currentTimeMillis(),
        minute: Long = 60_000L,
        hour: Long = 60 * minute
    ) {
        val matchedPartnerIds = listOf(
            "user_dana", "user_zaid", "user_maya",
            "user_lina", "user_rami", "user_hana"
        )
        matchedPartnerIds.forEachIndexed { index, partnerId ->
            db.swipeDao().insertSwipe(
                SwipeEntity(
                    targetUserId = partnerId,
                    liked = true,
                    swipedAt = now - (index + 1) * hour
                )
            )
        }

        db.matchDao().insertMatches(
            listOf(
                MatchEntity("match_dana", "user_dana", now - 20 * minute, hasStartedChat = false),
                MatchEntity("match_zaid", "user_zaid", now - 2 * hour, hasStartedChat = false),
                MatchEntity("match_maya", "user_maya", now - 5 * hour, hasStartedChat = false),
                MatchEntity("match_lina", "user_lina", now - 8 * hour, hasStartedChat = true),
                MatchEntity("match_rami", "user_rami", now - 20 * hour, hasStartedChat = true),
                MatchEntity("match_hana", "user_hana", now - 36 * hour, hasStartedChat = true)
            )
        )

        db.conversationDao().insertConversations(
            listOf(
                ConversationEntity(
                    id = "conv_lina",
                    partnerId = "user_lina",
                    lastMessageText = "هل جربت المقهى الجديد في حي السفارات؟ ☕",
                    lastMessageIsImage = false,
                    lastMessageTimestamp = now - 6 * minute,
                    unreadCount = 2
                ),
                ConversationEntity(
                    id = "conv_rami",
                    partnerId = "user_rami",
                    lastMessageText = "لقطة رائعة جداً! بأي كاميرا التقطتها؟",
                    lastMessageIsImage = false,
                    lastMessageTimestamp = now - 55 * minute,
                    unreadCount = 1
                ),
                ConversationEntity(
                    id = "conv_hana",
                    partnerId = "user_hana",
                    lastMessageText = "سأبدأ بقراءة الرواية الليلة، شكراً على الترشيح!",
                    lastMessageIsImage = false,
                    lastMessageTimestamp = now - 9 * hour,
                    unreadCount = 0
                )
            )
        )

        db.messageDao().insertMessages(
            listOf(
                MessageEntity(
                    id = "msg_lina_1",
                    conversationId = "conv_lina",
                    senderId = "user_lina",
                    text = "أهلاً بك! سررت جداً بالتطابق معك ✨",
                    timestamp = now - 45 * minute
                ),
                MessageEntity(
                    id = "msg_lina_2",
                    conversationId = "conv_lina",
                    senderId = CURRENT_USER_ID,
                    text = "أهلاً لينا! وأنا أيضاً، أعجبتني صورك واهتمامك بالتصميم.",
                    timestamp = now - 35 * minute
                ),
                MessageEntity(
                    id = "msg_lina_3",
                    conversationId = "conv_lina",
                    senderId = "user_lina",
                    text = "هذه لقطة من الغروب اليوم في طريقي للقهوة",
                    imageUri = DRAWABLE_SUNSET,
                    timestamp = now - 12 * minute
                ),
                MessageEntity(
                    id = "msg_lina_4",
                    conversationId = "conv_lina",
                    senderId = "user_lina",
                    text = "هل جربت المقهى الجديد في حي السفارات؟ ☕",
                    timestamp = now - 6 * minute
                ),
                MessageEntity(
                    id = "msg_rami_1",
                    conversationId = "conv_rami",
                    senderId = CURRENT_USER_ID,
                    text = "مرحباً رامي! كيف أجواء دبي هذا الأسبوع؟",
                    timestamp = now - 2 * hour
                ),
                MessageEntity(
                    id = "msg_rami_2",
                    conversationId = "conv_rami",
                    senderId = "user_rami",
                    text = "أهلاً أحمد! الأجواء رائعة ومثالية للتصوير المسائي.",
                    timestamp = now - 90 * minute
                ),
                MessageEntity(
                    id = "msg_rami_3",
                    conversationId = "conv_rami",
                    senderId = CURRENT_USER_ID,
                    text = "تفضل آخر صورة التقطتها لأفق المدينة",
                    imageUri = DRAWABLE_SKYLINE,
                    timestamp = now - 70 * minute
                ),
                MessageEntity(
                    id = "msg_rami_4",
                    conversationId = "conv_rami",
                    senderId = "user_rami",
                    text = "لقطة رائعة جداً! بأي كاميرا التقطتها؟",
                    timestamp = now - 55 * minute
                ),
                MessageEntity(
                    id = "msg_hana_1",
                    conversationId = "conv_hana",
                    senderId = "user_hana",
                    text = "مساء الخير! هل لديك ترشيح لرواية عربية ممتعة؟",
                    timestamp = now - 11 * hour
                ),
                MessageEntity(
                    id = "msg_hana_2",
                    conversationId = "conv_hana",
                    senderId = CURRENT_USER_ID,
                    text = "مساء النور هنا! أنصحك برواية «ساق البامبو»، أسلوبها رائع ومؤثر.",
                    timestamp = now - 10 * hour
                ),
                MessageEntity(
                    id = "msg_hana_3",
                    conversationId = "conv_hana",
                    senderId = "user_hana",
                    text = "سأبدأ بقراءة الرواية الليلة، شكراً على الترشيح!",
                    timestamp = now - 9 * hour
                )
            )
        )
    }

    fun createDemoCurrentUser(loggedIn: Boolean): UserEntity = UserEntity(
        id = CURRENT_USER_ID,
        email = DEMO_EMAIL,
        passwordHash = hashPassword(DEMO_PASSWORD),
        name = "أحمد",
        age = 26,
        gender = Gender.MALE.code,
        bio = "مهندس برمجيات أعشق القهوة المختصة والسفر والتصوير الفوتوغرافي. أبحث عن أصدقاء ورفقة جميلة.",
        city = "الرياض",
        distanceKm = 0,
        photosSerialized = UserEntity.serializePhotos(
            listOf(DRAWABLE_OMAR, DRAWABLE_SKYLINE, DRAWABLE_COFFEE)
        ),
        prefMinAge = 18,
        prefMaxAge = 45,
        prefGender = PreferredGender.ALL.code,
        prefMaxDistanceKm = 100,
        isCurrentUser = true,
        isLoggedIn = loggedIn,
        isOnline = true,
        hasLikedCurrentUser = false
    )
}
