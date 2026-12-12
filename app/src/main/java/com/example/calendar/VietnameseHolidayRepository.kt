package com.example.calendar

import com.example.model.HolidayCategory
import com.example.model.HolidayItem
import com.example.model.LunarDate
import com.example.model.SolarDate

/**
 * Provides accurate Vietnamese Solar, Vietnamese Lunar (Traditional), and International holidays
 * dynamically computed for any year in the infinite calendar.
 */
object VietnameseHolidayRepository {

    private data class SolarHolidaySpec(
        val id: String,
        val month: Int,
        val day: Int,
        val name: String,
        val shortName: String,
        val description: String,
        val category: HolidayCategory,
        val isPublicHoliday: Boolean = false,
    )

    private data class LunarHolidaySpec(
        val id: String,
        val month: Int,
        val day: Int,
        val name: String,
        val shortName: String,
        val description: String,
        val isPublicHoliday: Boolean = false,
    )

    private val FIXED_SOLAR_HOLIDAYS = listOf(
        // Vietnamese & Dual Public Holidays
        SolarHolidaySpec(
            id = "solar_new_year",
            month = 1, day = 1,
            name = "Tết Dương lịch",
            shortName = "Tết DL",
            description = "Ngày đầu tiên của năm mới theo Dương lịch. Ngày nghỉ lễ chính thức tại Việt Nam và toàn thế giới.",
            category = HolidayCategory.VIETNAM_SOLAR,
            isPublicHoliday = true,
        ),
        SolarHolidaySpec(
            id = "vn_party_day",
            month = 2, day = 3,
            name = "Ngày thành lập Đảng Cộng sản Việt Nam",
            shortName = "Thành lập Đảng",
            description = "Kỷ niệm ngày thành lập Đảng Cộng sản Việt Nam (03/02/1930).",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "intl_valentine",
            month = 2, day = 14,
            name = "Ngày Lễ Tình nhân (Valentine)",
            shortName = "Valentine",
            description = "Ngày quốc tế tôn vinh tình yêu đôi lứa và sự gắn kết yêu thương.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "vn_doctors_day",
            month = 2, day = 27,
            name = "Ngày Thầy thuốc Việt Nam",
            shortName = "Thầy thuốc VN",
            description = "Tri ân đội ngũ y bác sĩ và những người công tác trong ngành y tế Việt Nam.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "intl_womens_day",
            month = 3, day = 8,
            name = "Ngày Quốc tế Phụ nữ",
            shortName = "Quốc tế PN",
            description = "Tôn vinh vai trò, đóng góp và vẻ đẹp của phụ nữ trên toàn thế giới.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "intl_happiness",
            month = 3, day = 20,
            name = "Ngày Quốc tế Hạnh phúc",
            shortName = "QT Hạnh phúc",
            description = "Ngày Liên Hợp Quốc phát động nhằm lan tỏa niềm vui, hòa bình và hạnh phúc.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "vn_youth_union",
            month = 3, day = 26,
            name = "Ngày thành lập Đoàn TNCS Hồ Chí Minh",
            shortName = "Ngày thành lập Đoàn",
            description = "Kỷ niệm ngày thành lập tổ chức Đoàn Thanh niên Cộng sản Hồ Chí Minh (26/03/1931).",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "intl_april_fools",
            month = 4, day = 1,
            name = "Ngày Cá tháng Tư",
            shortName = "Cá tháng Tư",
            description = "Ngày Quốc tế nói đùa với những câu chuyện hài hước vui vẻ.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "intl_health_day",
            month = 4, day = 7,
            name = "Ngày Sức khỏe Thế giới",
            shortName = "Sức khỏe TG",
            description = "Ngày kỷ niệm thành lập Tổ chức Y tế Thế giới (WHO), nâng cao nhận thức chăm sóc sức khỏe.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "intl_earth_day",
            month = 4, day = 22,
            name = "Ngày Trái Đất",
            shortName = "Ngày Trái Đất",
            description = "Ngày hành động toàn cầu vì môi trường xanh và bảo vệ hành tinh.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "vn_reunification",
            month = 4, day = 30,
            name = "Ngày Giải phóng miền Nam, Thống nhất đất nước",
            shortName = "Giải phóng 30/4",
            description = "Kỷ niệm Đại thắng mùa Xuân 30/04/1975, thống nhất đất nước. Ngày nghỉ lễ quốc gia.",
            category = HolidayCategory.VIETNAM_SOLAR,
            isPublicHoliday = true,
        ),
        SolarHolidaySpec(
            id = "intl_labor_day",
            month = 5, day = 1,
            name = "Ngày Quốc tế Lao động",
            shortName = "QT Lao động",
            description = "Ngày hội của người lao động trên toàn thế giới và ngày nghỉ lễ chính thức tại Việt Nam.",
            category = HolidayCategory.INTERNATIONAL,
            isPublicHoliday = true,
        ),
        SolarHolidaySpec(
            id = "vn_dien_bien_phu",
            month = 5, day = 7,
            name = "Ngày Chiến thắng Điện Biên Phủ",
            shortName = "Điện Biên Phủ",
            description = "Kỷ niệm chiến thắng lịch sử Điện Biên Phủ lừng lẫy năm châu (07/05/1954).",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_uncle_ho_birthday",
            month = 5, day = 19,
            name = "Ngày sinh Chủ tịch Hồ Chí Minh",
            shortName = "Sinh nhật Bác",
            description = "Kỷ niệm ngày sinh Chủ tịch Hồ Chí Minh (19/05/1890), vị lãnh tụ kính yêu của dân tộc Việt Nam.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "intl_childrens_day",
            month = 6, day = 1,
            name = "Ngày Quốc tế Thiếu nhi",
            shortName = "QT Thiếu nhi",
            description = "Ngày hội dành riêng cho trẻ em, tôn vinh quyền được yêu thương và bảo vệ của thiếu nhi.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "intl_environment_day",
            month = 6, day = 5,
            name = "Ngày Môi trường Thế giới",
            shortName = "Môi trường TG",
            description = "Ngày toàn cầu thúc đẩy lối sống bền vững và bảo vệ hệ sinh thái tự nhiên.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "vn_press_day",
            month = 6, day = 21,
            name = "Ngày Báo chí Cách mạng Việt Nam",
            shortName = "Báo chí VN",
            description = "Kỷ niệm ngày ra mắt báo Thanh Niên (21/06/1925), tôn vinh những người làm báo Việt Nam.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_family_day",
            month = 6, day = 28,
            name = "Ngày Gia đình Việt Nam",
            shortName = "Gia đình VN",
            description = "Tôn vinh giá trị nhân văn sâu sắc của mái ấm gia đình Việt Nam.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_war_invalids",
            month = 7, day = 27,
            name = "Ngày Thương binh – Liệt sĩ",
            shortName = "Thương binh LS",
            description = "Ngày tưởng niệm, tri ân sâu sắc các anh hùng liệt sĩ và thương bệnh binh vì Tổ quốc.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_august_revolution",
            month = 8, day = 19,
            name = "Ngày Cách mạng Tháng Tám thành công",
            shortName = "CM Tháng Tám",
            description = "Kỷ niệm thắng lợi của Cách mạng Tháng Tám năm 1945.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_national_day",
            month = 9, day = 2,
            name = "Ngày Quốc khánh nước CHXHCN Việt Nam",
            shortName = "Quốc khánh 2/9",
            description = "Kỷ niệm ngày Chủ tịch Hồ Chí Minh đọc Tuyên ngôn Độc lập (02/09/1945). Ngày nghỉ lễ trọng đại của đất nước.",
            category = HolidayCategory.VIETNAM_SOLAR,
            isPublicHoliday = true,
        ),
        SolarHolidaySpec(
            id = "intl_elderly_day",
            month = 10, day = 1,
            name = "Ngày Quốc tế Người cao tuổi",
            shortName = "QT Người cao tuổi",
            description = "Tôn vinh và bày tỏ lòng kính trọng đối với thế hệ ông bà, người cao tuổi.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "vn_hanoi_liberation",
            month = 10, day = 10,
            name = "Ngày Giải phóng Thủ đô Hà Nội",
            shortName = "Giải phóng Thủ đô",
            description = "Kỷ niệm ngày tiếp quản và giải phóng Thủ đô Hà Nội (10/10/1954).",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_entrepreneurs_day",
            month = 10, day = 13,
            name = "Ngày Doanh nhân Việt Nam",
            shortName = "Doanh nhân VN",
            description = "Tôn vinh cộng đồng doanh nhân Việt Nam đóng góp vào sự phát triển kinh tế đất nước.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_womens_day",
            month = 10, day = 20,
            name = "Ngày Phụ nữ Việt Nam",
            shortName = "Phụ nữ VN",
            description = "Kỷ niệm thành lập Hội Liên hiệp Phụ nữ Việt Nam, tri ân những người mẹ, người chị, người em.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "intl_halloween",
            month = 10, day = 31,
            name = "Lễ hội Halloween",
            shortName = "Halloween",
            description = "Lễ hội hóa trang truyền thống phổ biến vào đêm cuối tháng 10.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "intl_mens_day",
            month = 11, day = 19,
            name = "Ngày Quốc tế Nam giới",
            shortName = "QT Nam giới",
            description = "Ngày tôn vinh sức khỏe, vai trò tích cực của nam giới trong gia đình và xã hội.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "vn_teachers_day",
            month = 11, day = 20,
            name = "Ngày Nhà giáo Việt Nam",
            shortName = "Nhà giáo VN",
            description = "Ngày truyền thống Tôn sư trọng đạo, tri ân các thầy cô giáo Việt Nam.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "vn_peoples_army",
            month = 12, day = 22,
            name = "Ngày thành lập Quân đội Nhân dân Việt Nam",
            shortName = "QĐND Việt Nam",
            description = "Kỷ niệm ngày thành lập Quân đội Nhân dân Việt Nam (22/12/1944) và Ngày hội Quốc phòng toàn dân.",
            category = HolidayCategory.VIETNAM_SOLAR,
        ),
        SolarHolidaySpec(
            id = "intl_christmas_eve",
            month = 12, day = 24,
            name = "Đêm Giáng Sinh (Noel)",
            shortName = "Đêm Noel",
            description = "Đêm vọng Lễ Giáng Sinh ấm áp, sum vầy bên gia đình và người thân.",
            category = HolidayCategory.INTERNATIONAL,
        ),
        SolarHolidaySpec(
            id = "intl_christmas",
            month = 12, day = 25,
            name = "Lễ Giáng Sinh (Christmas)",
            shortName = "Giáng Sinh",
            description = "Ngày lễ quốc tế mừng Chúa Giáng Sinh, lan tỏa yêu thương và bình an.",
            category = HolidayCategory.INTERNATIONAL,
        ),
    )

    private val FIXED_LUNAR_HOLIDAYS = listOf(
        LunarHolidaySpec(
            id = "lunar_tet_1",
            month = 1, day = 1,
            name = "Mùng 1 Tết Nguyên Đán",
            shortName = "Mùng 1 Tết",
            description = "Ngày đầu năm mới Âm lịch – Tết cổ truyền thiêng liêng nhất của dân tộc Việt Nam. Chúc Tết gia đình, xông đất cầu an.",
            isPublicHoliday = true,
        ),
        LunarHolidaySpec(
            id = "lunar_tet_2",
            month = 1, day = 2,
            name = "Mùng 2 Tết Nguyên Đán",
            shortName = "Mùng 2 Tết",
            description = "Ngày lễ cổ truyền mừng năm mới Âm lịch, thăm hỏi chúc Tết bên ngoại và họ hàng.",
            isPublicHoliday = true,
        ),
        LunarHolidaySpec(
            id = "lunar_tet_3",
            month = 1, day = 3,
            name = "Mùng 3 Tết Nguyên Đán",
            shortName = "Mùng 3 Tết",
            description = "Mùng ba Tết Thầy – truyền thống tri ân thầy cô và hóa vàng tiễn ông bà.",
            isPublicHoliday = true,
        ),
        LunarHolidaySpec(
            id = "lunar_khai_ha",
            month = 1, day = 7,
            name = "Ngày Khai Hạ",
            shortName = "Khai Hạ",
            description = "Ngày hạ cây nêu sau dịp Tết Nguyên Đán, khởi đầu nhịp làm việc đầu xuân.",
        ),
        LunarHolidaySpec(
            id = "lunar_via_than_tai",
            month = 1, day = 10,
            name = "Ngày Vía Thần Tài",
            shortName = "Vía Thần Tài",
            description = "Ngày mùng 10 tháng Giêng, người Việt cầu mong một năm kinh doanh hanh thông, tài lộc dồi dào.",
        ),
        LunarHolidaySpec(
            id = "lunar_ram_thang_gieng",
            month = 1, day = 15,
            name = "Tết Nguyên Tiêu (Rằm tháng Giêng)",
            shortName = "Rằm tháng Giêng",
            description = "Đêm trăng tròn đầu tiên của năm mới. Lễ Phật quanh năm không bằng Rằm tháng Giêng.",
        ),
        LunarHolidaySpec(
            id = "lunar_han_thuc",
            month = 3, day = 3,
            name = "Tết Hàn Thực",
            shortName = "Tết Hàn Thực",
            description = "Ngày làm bánh trôi, bánh chay dâng cúng tổ tiên tưởng nhớ cội nguồn.",
        ),
        LunarHolidaySpec(
            id = "lunar_hung_kings",
            month = 3, day = 10,
            name = "Giỗ Tổ Hùng Vương",
            shortName = "Giỗ Tổ HV",
            description = "Quốc lễ tưởng nhớ công lao dựng nước của các Vua Hùng. Ngày nghỉ lễ chính thức trên toàn quốc.",
            isPublicHoliday = true,
        ),
        LunarHolidaySpec(
            id = "lunar_phat_dan",
            month = 4, day = 15,
            name = "Lễ Phật Đản (Vesak)",
            shortName = "Lễ Phật Đản",
            description = "Đại lễ kỷ niệm ngày Đức Phật Thích Ca Mâu Ni đản sinh, hướng tới từ bi và hòa bình.",
        ),
        LunarHolidaySpec(
            id = "lunar_doan_ngo",
            month = 5, day = 5,
            name = "Tết Đoan Ngọ",
            shortName = "Tết Đoan Ngọ",
            description = "Tết diệt sâu bọ giữa mùa hè với cơm rượu nếp, bánh ú tro và trái cây đầu mùa.",
        ),
        LunarHolidaySpec(
            id = "lunar_that_tich",
            month = 7, day = 7,
            name = "Lễ Thất Tịch",
            shortName = "Lễ Thất Tịch",
            description = "Ngày Ngưu Lang – Chức Nữ gặp nhau bên cầu Ô Thước, cầu duyên lành và hạnh phúc.",
        ),
        LunarHolidaySpec(
            id = "lunar_vu_lan",
            month = 7, day = 15,
            name = "Lễ Vu Lan (Rằm tháng Bảy)",
            shortName = "Lễ Vu Lan",
            description = "Đại lễ báo hiếu cha mẹ, tưởng nhớ ông bà tổ tiên và cầu siêu độ.",
        ),
        LunarHolidaySpec(
            id = "lunar_trung_thu",
            month = 8, day = 15,
            name = "Tết Trung Thu",
            shortName = "Tết Trung Thu",
            description = "Tết Đoàn Viên và Tết Thiếu Nhi với đèn ông sao, múa lân, bánh nướng, bánh dẻo dưới trăng rằm.",
        ),
        LunarHolidaySpec(
            id = "lunar_trung_cuu",
            month = 9, day = 9,
            name = "Tết Trùng Cửu",
            shortName = "Trùng Cửu",
            description = "Ngày hội mùa thu cầu trường thọ, bình an và thưởng trà hoa cúc.",
        ),
        LunarHolidaySpec(
            id = "lunar_com_moi",
            month = 10, day = 10,
            name = "Tết Cơm Mới (Trùng Thập)",
            shortName = "Tết Cơm Mới",
            description = "Lễ tạ ơn trời đất và tổ tiên sau vụ mùa thu hoạch lúa mới.",
        ),
        LunarHolidaySpec(
            id = "lunar_ha_nguyen",
            month = 10, day = 15,
            name = "Tết Hạ Nguyên",
            shortName = "Tết Hạ Nguyên",
            description = "Rằm tháng Mười, lễ tạ ơn thần linh và tổ tiên vào dịp cuối mùa thu hoạch.",
        ),
        LunarHolidaySpec(
            id = "lunar_ong_tao",
            month = 12, day = 23,
            name = "Lễ cúng Ông Công Ông Táo",
            shortName = "Ông Táo 23 Chạp",
            description = "Tiễn Táo Quân chầu trời báo cáo chuyện năm cũ, mở đầu không khí chuẩn bị đón Tết.",
        ),
    )

    /**
     * Find the n-th occurrence of a specific weekday (0=Sun..6=Sat) in a given solar month/year.
     */
    private fun nthWeekdayOfMonth(year: Int, month: Int, weekdayIndex: Int, nth: Int): SolarDate {
        val firstOfMonth = SolarDate(1, month, year)
        val delta = (weekdayIndex - firstOfMonth.dayOfWeekIndex + 7) % 7
        val day = 1 + delta + (nth - 1) * 7
        return SolarDate(day, month, year)
    }

    private fun getMovingInternationalHolidays(year: Int): List<HolidayItem> {
        val mothersDay = nthWeekdayOfMonth(year, 5, 0, 2) // 2nd Sunday of May
        val fathersDay = nthWeekdayOfMonth(year, 6, 0, 3) // 3rd Sunday of June
        val thanksgiving = nthWeekdayOfMonth(year, 11, 4, 4) // 4th Thursday of November

        return listOf(
            HolidayItem(
                id = "intl_mothers_day_$year",
                name = "Ngày của Mẹ (Mother's Day)",
                shortName = "Ngày của Mẹ",
                description = "Chủ Nhật thứ hai của tháng 5 – ngày tri ân tình yêu bao la của những người mẹ trên thế giới.",
                category = HolidayCategory.INTERNATIONAL,
                solarDate = mothersDay,
                lunarDate = VietnameseLunarCalendar.solarToLunar(mothersDay),
            ),
            HolidayItem(
                id = "intl_fathers_day_$year",
                name = "Ngày của Cha (Father's Day)",
                shortName = "Ngày của Cha",
                description = "Chủ Nhật thứ ba của tháng 6 – ngày tôn vinh công lao và tình thương của người cha.",
                category = HolidayCategory.INTERNATIONAL,
                solarDate = fathersDay,
                lunarDate = VietnameseLunarCalendar.solarToLunar(fathersDay),
            ),
            HolidayItem(
                id = "intl_thanksgiving_$year",
                name = "Lễ Tạ ơn (Thanksgiving)",
                shortName = "Lễ Tạ ơn",
                description = "Thứ Năm thứ tư của tháng 11 – ngày lễ quốc tế bày tỏ lòng biết ơn và sum họp gia đình.",
                category = HolidayCategory.INTERNATIONAL,
                solarDate = thanksgiving,
                lunarDate = VietnameseLunarCalendar.solarToLunar(thanksgiving),
            ),
        )
    }

    /**
     * Returns all holidays occurring on a specific solar/lunar date.
     */
    fun getHolidaysForDate(solarDate: SolarDate, lunarDate: LunarDate): List<HolidayItem> {
        val result = mutableListOf<HolidayItem>()

        // 1. Fixed Solar holidays
        FIXED_SOLAR_HOLIDAYS
            .filter { it.month == solarDate.month && it.day == solarDate.day }
            .forEach { spec ->
                result.add(
                    HolidayItem(
                        id = "${spec.id}_${solarDate.year}",
                        name = spec.name,
                        shortName = spec.shortName,
                        description = spec.description,
                        category = spec.category,
                        solarDate = solarDate,
                        lunarDate = lunarDate,
                        isPublicHoliday = spec.isPublicHoliday,
                        isLunarAnchored = false,
                    )
                )
            }

        // 2. Moving International holidays
        getMovingInternationalHolidays(solarDate.year)
            .filter { it.solarDate == solarDate }
            .forEach { result.add(it) }

        // 3. Fixed Lunar holidays (non-leap month)
        if (!lunarDate.isLeap) {
            FIXED_LUNAR_HOLIDAYS
                .filter { it.month == lunarDate.month && it.day == lunarDate.day }
                .forEach { spec ->
                    result.add(
                        HolidayItem(
                            id = "${spec.id}_${lunarDate.year}",
                            name = spec.name,
                            shortName = spec.shortName,
                            description = spec.description,
                            category = HolidayCategory.VIETNAM_LUNAR,
                            solarDate = solarDate,
                            lunarDate = lunarDate,
                            isPublicHoliday = spec.isPublicHoliday,
                            isLunarAnchored = true,
                        )
                    )
                }

            // Dynamic Tất Niên / Giao Thừa (29 or 30 tháng Chạp depending on month length)
            if (lunarDate.month == 12) {
                val month12Length = VietnameseLunarCalendar.getLunarMonthLength(12, lunarDate.year, false)
                if (lunarDate.day == month12Length) {
                    result.add(
                        HolidayItem(
                            id = "lunar_giao_thua_${lunarDate.year}",
                            name = "Đêm Giao Thừa – Tất Niên ($month12Length Tết)",
                            shortName = "Giao Thừa",
                            description = "Ngày cuối cùng của năm Âm lịch, gia đình sum họp bên mâm cơm Tất Niên đón thời khắc chuyển giao năm mới.",
                            category = HolidayCategory.VIETNAM_LUNAR,
                            solarDate = solarDate,
                            lunarDate = lunarDate,
                            isPublicHoliday = true,
                            isLunarAnchored = true,
                        )
                    )
                }
            }
        }

        return result
    }

    /**
     * Returns all Vietnamese & International holidays sorted chronologically for any given solar year.
     */
    fun getHolidaysForSolarYear(solarYear: Int): List<HolidayItem> {
        val items = mutableListOf<HolidayItem>()

        // Fixed solar holidays
        for (spec in FIXED_SOLAR_HOLIDAYS) {
            val sDate = SolarDate(spec.day, spec.month, solarYear)
            items.add(
                HolidayItem(
                    id = "${spec.id}_$solarYear",
                    name = spec.name,
                    shortName = spec.shortName,
                    description = spec.description,
                    category = spec.category,
                    solarDate = sDate,
                    lunarDate = VietnameseLunarCalendar.solarToLunar(sDate),
                    isPublicHoliday = spec.isPublicHoliday,
                    isLunarAnchored = false,
                )
            )
        }

        // Moving international holidays
        items.addAll(getMovingInternationalHolidays(solarYear))

        // Lunar holidays whose converted solar date falls in solarYear
        // Check lunarYear = solarYear - 1 (for late Chạp in Jan/Feb) and lunarYear = solarYear
        for (lYear in (solarYear - 1)..solarYear) {
            for (spec in FIXED_LUNAR_HOLIDAYS) {
                val sDate = VietnameseLunarCalendar.lunarToSolar(spec.day, spec.month, lYear, false)
                if (sDate != null && sDate.year == solarYear) {
                    items.add(
                        HolidayItem(
                            id = "${spec.id}_$lYear",
                            name = spec.name,
                            shortName = spec.shortName,
                            description = spec.description,
                            category = HolidayCategory.VIETNAM_LUNAR,
                            solarDate = sDate,
                            lunarDate = LunarDate(spec.day, spec.month, lYear, false, sDate.julianDay),
                            isPublicHoliday = spec.isPublicHoliday,
                            isLunarAnchored = true,
                        )
                    )
                }
            }

            // Giao Thừa (last day of lunar month 12)
            val m12Len = VietnameseLunarCalendar.getLunarMonthLength(12, lYear, false)
            val giaoThuaSolar = VietnameseLunarCalendar.lunarToSolar(m12Len, 12, lYear, false)
            if (giaoThuaSolar != null && giaoThuaSolar.year == solarYear) {
                items.add(
                    HolidayItem(
                        id = "lunar_giao_thua_$lYear",
                        name = "Đêm Giao Thừa – Tất Niên ($m12Len Tết)",
                        shortName = "Giao Thừa",
                        description = "Ngày cuối cùng của năm Âm lịch, gia đình sum họp đón giao thừa bước sang năm mới.",
                        category = HolidayCategory.VIETNAM_LUNAR,
                        solarDate = giaoThuaSolar,
                        lunarDate = LunarDate(m12Len, 12, lYear, false, giaoThuaSolar.julianDay),
                        isPublicHoliday = true,
                        isLunarAnchored = true,
                    )
                )
            }
        }

        return items.sortedWith(compareBy<HolidayItem> { it.solarDate.julianDay }.thenByDescending { it.isPublicHoliday })
    }

    /**
     * Finds the very next upcoming holiday on or after [fromDate].
     */
    fun getNextUpcomingHoliday(fromDate: SolarDate): HolidayItem? {
        val currentYearHolidays = getHolidaysForSolarYear(fromDate.year)
        val foundThisYear = currentYearHolidays.firstOrNull { it.solarDate >= fromDate }
        if (foundThisYear != null) return foundThisYear
        return getHolidaysForSolarYear(fromDate.year + 1).firstOrNull()
    }
}
