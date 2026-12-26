package com.example.data.model

enum class UniversityType(val label: String) {
    FEDERAL("Federal"),
    STATE("State"),
    PRIVATE("Private")
}

data class NigerianUniversity(
    val id: String,
    val name: String,
    val shortName: String,
    val state: String,
    val type: UniversityType,
    val defaultScale: Int, // 5 or 4
    val defaultSemesterStyle: Int = 0, // 0 = 1st/2nd Semester, 1 = Harmattan/Rain
    val departments: List<String>
)

object UniversityCatalog {

    private val generalSciences = listOf(
        "Computer Science",
        "Mathematics",
        "Physics",
        "Chemistry",
        "Biochemistry",
        "Microbiology",
        "Botany",
        "Zoology",
        "Statistics",
        "Geology",
        "Industrial Chemistry"
    )

    private val engineeringCore = listOf(
        "Civil Engineering",
        "Mechanical Engineering",
        "Electrical & Electronics Engineering",
        "Computer Engineering",
        "Chemical Engineering",
        "Petroleum & Gas Engineering",
        "Systems Engineering",
        "Metallurgical & Materials Engineering"
    )

    private val techEngineering = listOf(
        "Civil Engineering",
        "Mechanical Engineering",
        "Electrical & Electronics Engineering",
        "Computer Engineering",
        "Agricultural & Environmental Engineering",
        "Mechatronics Engineering",
        "Industrial & Production Engineering",
        "Mining Engineering",
        "Food Science & Technology"
    )

    private val medicalHealth = listOf(
        "Medicine & Surgery",
        "Nursing Science",
        "Pharmacy",
        "Physiotherapy",
        "Medical Laboratory Science",
        "Anatomy",
        "Physiology",
        "Dentistry",
        "Public Health"
    )

    private val socialManagement = listOf(
        "Economics",
        "Accounting",
        "Business Administration",
        "Banking & Finance",
        "Political Science",
        "Sociology",
        "Psychology",
        "Mass Communication",
        "International Relations",
        "Insurance & Actuarial Science"
    )

    private val artsLaw = listOf(
        "Law (LL.B)",
        "English Language & Literature",
        "History & International Studies",
        "Philosophy",
        "Linguistics",
        "Theatre Arts & Film Studies",
        "Creative Arts"
    )

    private val environmental = listOf(
        "Architecture",
        "Estate Management",
        "Quantity Surveying",
        "Urban & Regional Planning",
        "Building Technology",
        "Surveying & Geoinformatics"
    )

    private val computingSuite = listOf(
        "Computer Science",
        "Software Engineering",
        "Cybersecurity",
        "Data Science",
        "Information Technology",
        "Information Systems"
    )

    private val agriculture = listOf(
        "Agronomy",
        "Animal Science",
        "Agricultural Economics",
        "Soil Science",
        "Fisheries & Aquaculture",
        "Forestry & Wildlife Management",
        "Food Science & Technology"
    )

    private val education = listOf(
        "Educational Management",
        "Guidance & Counselling",
        "Science Education",
        "Mathematics Education",
        "Computer Science Education",
        "English Education"
    )

    private fun merge(vararg lists: List<String>): List<String> =
        lists.flatMap { it }.distinct().sorted()

    val universities: List<NigerianUniversity> = listOf(
        // Federal Universities
        NigerianUniversity(
            id = "unilag",
            name = "University of Lagos",
            shortName = "UNILAG",
            state = "Lagos",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, education)
        ),
        NigerianUniversity(
            id = "ui",
            name = "University of Ibadan",
            shortName = "UI",
            state = "Oyo",
            type = UniversityType.FEDERAL,
            defaultScale = 4,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, artsLaw, socialManagement, generalSciences, agriculture, education,
                listOf("Civil Engineering", "Mechanical Engineering", "Electrical & Electronics Engineering", "Industrial & Production Engineering", "Petroleum Engineering", "Veterinary Medicine", "Forestry & Wood Technology")
            )
        ),
        NigerianUniversity(
            id = "oau",
            name = "Obafemi Awolowo University",
            shortName = "OAU",
            state = "Osun",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 1,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture,
                listOf("Computer Science & Engineering", "Electronic & Electrical Engineering", "Material Science & Engineering", "Local Government Studies")
            )
        ),
        NigerianUniversity(
            id = "abu",
            name = "Ahmadu Bello University",
            shortName = "ABU",
            state = "Kaduna",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture, education,
                listOf("Veterinary Medicine", "Water Resources Engineering", "Polymer & Textile Engineering", "Aerospace Engineering")
            )
        ),
        NigerianUniversity(
            id = "unn",
            name = "University of Nigeria, Nsukka",
            shortName = "UNN",
            state = "Enugu",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture, education,
                listOf("Veterinary Medicine", "Home Science & Nutrition", "Electronic Engineering")
            )
        ),
        NigerianUniversity(
            id = "uniben",
            name = "University of Benin",
            shortName = "UNIBEN",
            state = "Edo",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Production Engineering", "Structural Engineering", "Optometry")
            )
        ),
        NigerianUniversity(
            id = "unilorin",
            name = "University of Ilorin",
            shortName = "UNILORIN",
            state = "Kwara",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 1,
            departments = merge(
                computingSuite, techEngineering, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Biomedical Engineering", "Water Resources & Environmental Engineering", "Optometry & Vision Science", "Telecommunication Science")
            )
        ),
        NigerianUniversity(
            id = "uniport",
            name = "University of Port Harcourt",
            shortName = "UNIPORT",
            state = "Rivers",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Petroleum Engineering", "Gas Engineering", "Environmental Engineering")
            )
        ),
        NigerianUniversity(
            id = "futa",
            name = "Federal University of Technology, Akure",
            shortName = "FUTA",
            state = "Ondo",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, environmental, generalSciences, agriculture,
                listOf("Information & Communication Technology", "Remote Sensing & GIS", "Meteorology & Climate Science", "Marine Science & Technology", "Project Management Technology", "Transport Management Technology", "Applied Geophysics", "Applied Geology")
            )
        ),
        NigerianUniversity(
            id = "futo",
            name = "Federal University of Technology, Owerri",
            shortName = "FUTO",
            state = "Imo",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 1,
            departments = merge(
                computingSuite, techEngineering, environmental, generalSciences, agriculture,
                listOf("Biomedical Engineering", "Polymer & Textile Engineering", "Petroleum Engineering", "Maritime Management Technology", "Project Management Technology", "Optometry", "Prosthetics & Orthotics")
            )
        ),
        NigerianUniversity(
            id = "futminna",
            name = "Federal University of Technology, Minna",
            shortName = "FUTMINNA",
            state = "Niger",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, environmental, generalSciences, agriculture,
                listOf("Chemical Engineering", "Telecommunication Engineering", "Information & Media Technology", "Project Management Technology")
            )
        ),
        NigerianUniversity(
            id = "buk",
            name = "Bayero University, Kano",
            shortName = "BUK",
            state = "Kano",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Environmental Management", "Information & Media Studies", "Islamic Studies")
            )
        ),
        NigerianUniversity(
            id = "uniabuja",
            name = "University of Abuja",
            shortName = "UNIABUJA",
            state = "FCT Abuja",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Public Administration", "Veterinary Medicine", "Statistics")
            )
        ),
        NigerianUniversity(
            id = "unijos",
            name = "University of Jos",
            shortName = "UNIJOS",
            state = "Plateau",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, education,
                listOf("Civil Engineering", "Electrical & Electronics Engineering", "Mechanical Engineering", "Mining Engineering", "Veterinary Medicine")
            )
        ),
        NigerianUniversity(
            id = "unical",
            name = "University of Calabar",
            shortName = "UNICAL",
            state = "Cross River",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Civil Engineering", "Electrical Engineering", "Petroleum Engineering", "Radiography", "Public Health", "Marine Biology")
            )
        ),
        NigerianUniversity(
            id = "unizik",
            name = "Nnamdi Azikiwe University",
            shortName = "UNIZIK",
            state = "Anambra",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture, education,
                listOf("Industrial & Production Engineering", "Electronics & Computer Engineering", "Radiography & Radiological Sciences")
            )
        ),
        NigerianUniversity(
            id = "funaab",
            name = "Federal University of Agriculture, Abeokuta",
            shortName = "FUNAAB",
            state = "Ogun",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, agriculture, generalSciences,
                listOf("Agricultural & Bio-Resources Engineering", "Civil Engineering", "Electrical & Electronics Engineering", "Mechanical Engineering", "Mechatronics Engineering", "Veterinary Medicine", "Nutrition & Dietetics", "Hospitality & Tourism", "Environmental Management & Toxicology")
            )
        ),
        NigerianUniversity(
            id = "fuoye",
            name = "Federal University, Oye-Ekiti",
            shortName = "FUOYE",
            state = "Ekiti",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, socialManagement, artsLaw, generalSciences, agriculture,
                listOf("Mechatronics Engineering", "Nursing Science", "Pharmacy", "Radiography", "Demography & Social Statistics", "Peace & Conflict Resolution", "Public Administration")
            )
        ),
        NigerianUniversity(
            id = "uniuyo",
            name = "University of Uyo",
            shortName = "UNIUYO",
            state = "Akwa Ibom",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture, education
            )
        ),
        NigerianUniversity(
            id = "unimaid",
            name = "University of Maiduguri",
            shortName = "UNIMAID",
            state = "Borno",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Veterinary Medicine", "Public Administration")
            )
        ),
        NigerianUniversity(
            id = "udusok",
            name = "Usmanu Danfodiyo University, Sokoto",
            shortName = "UDUSOK",
            state = "Sokoto",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Civil Engineering", "Electrical Engineering", "Mechanical Engineering", "Veterinary Medicine")
            )
        ),
        NigerianUniversity(
            id = "atbu",
            name = "Abubakar Tafawa Balewa University",
            shortName = "ATBU",
            state = "Bauchi",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, environmental, generalSciences, agriculture,
                listOf("Medicine & Surgery", "Chemical Engineering", "Petroleum Engineering", "Mechatronics Engineering")
            )
        ),
        NigerianUniversity(
            id = "fulokoja",
            name = "Federal University, Lokoja",
            shortName = "FULOKOJA",
            state = "Kogi",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, generalSciences, socialManagement, artsLaw, education,
                listOf("Medicine & Surgery", "Nursing Science", "Geography")
            )
        ),
        NigerianUniversity(
            id = "mouau",
            name = "Michael Okpara University of Agriculture",
            shortName = "MOUAU",
            state = "Abia",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, agriculture, generalSciences,
                listOf("Accounting", "Banking & Finance", "Business Administration", "Veterinary Medicine", "Hotel Management & Tourism")
            )
        ),
        NigerianUniversity(
            id = "fupre",
            name = "Federal University of Petroleum Resources",
            shortName = "FUPRE",
            state = "Delta",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite,
                listOf("Petroleum Engineering", "Chemical Engineering", "Electrical & Electronics Engineering", "Mechanical Engineering", "Marine Engineering", "Civil Engineering", "Physics", "Chemistry", "Industrial Chemistry", "Earth Sciences", "Environmental Management & Toxicology", "Mathematics")
            )
        ),
        NigerianUniversity(
            id = "nou",
            name = "National Open University of Nigeria",
            shortName = "NOUN",
            state = "FCT Abuja",
            type = UniversityType.FEDERAL,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, socialManagement, artsLaw, generalSciences, education,
                listOf("Public Health", "Nursing Science", "Criminology & Security Studies", "Peace Studies & Conflict Resolution", "Public Administration")
            )
        ),

        // State Universities
        NigerianUniversity(
            id = "lasu",
            name = "Lagos State University",
            shortName = "LASU",
            state = "Lagos",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, generalSciences, education,
                listOf("Chemical & Polymer Engineering", "Electronics & Computer Engineering", "Mechanical Engineering", "Aeronautical & Astronautical Engineering", "Transport Management", "Industrial Relations & Personnel Management", "Dentistry")
            )
        ),
        NigerianUniversity(
            id = "lautech",
            name = "Ladoke Akintola University of Technology",
            shortName = "LAUTECH",
            state = "Oyo",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 1,
            departments = merge(
                computingSuite, techEngineering, medicalHealth, environmental, generalSciences, agriculture,
                listOf("Accounting", "Marketing", "Transport Management", "Pure & Applied Mathematics", "Pure & Applied Physics", "Pure & Applied Chemistry", "Chemical Engineering")
            )
        ),
        NigerianUniversity(
            id = "oou",
            name = "Olabisi Onabanjo University",
            shortName = "OOU",
            state = "Ogun",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 1,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture, education
            )
        ),
        NigerianUniversity(
            id = "eksu",
            name = "Ekiti State University",
            shortName = "EKSU",
            state = "Ekiti",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education
            )
        ),
        NigerianUniversity(
            id = "rsu",
            name = "Rivers State University",
            shortName = "RSU",
            state = "Rivers",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, environmental, socialManagement, artsLaw, generalSciences, agriculture,
                listOf("Marine Engineering", "Petroleum Engineering", "Medicine & Surgery", "Nursing Science", "Medical Laboratory Science")
            )
        ),
        NigerianUniversity(
            id = "delsu",
            name = "Delta State University",
            shortName = "DELSU",
            state = "Delta",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture, education
            )
        ),
        NigerianUniversity(
            id = "aau",
            name = "Ambrose Alli University",
            shortName = "AAU",
            state = "Edo",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture, education
            )
        ),
        NigerianUniversity(
            id = "kwasu",
            name = "Kwara State University",
            shortName = "KWASU",
            state = "Kwara",
            type = UniversityType.STATE,
            defaultScale = 4,
            defaultSemesterStyle = 1,
            departments = merge(
                computingSuite, techEngineering, socialManagement, artsLaw, generalSciences, agriculture,
                listOf("Aeronautical & Astronautical Engineering", "Material Science & Engineering", "Medical Laboratory Science", "Public Health", "Business & Entrepreneurship")
            )
        ),
        NigerianUniversity(
            id = "aaua",
            name = "Adekunle Ajasin University",
            shortName = "AAUA",
            state = "Ondo",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Public Administration", "Criminology & Security Studies")
            )
        ),
        NigerianUniversity(
            id = "esut",
            name = "Enugu State University of Science & Tech",
            shortName = "ESUT",
            state = "Enugu",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, environmental, generalSciences, agriculture,
                listOf("Law (LL.B)", "Public Administration")
            )
        ),
        NigerianUniversity(
            id = "nsuk",
            name = "Nasarawa State University, Keffi",
            shortName = "NSUK",
            state = "Nasarawa",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, socialManagement, artsLaw, generalSciences, agriculture, education,
                listOf("Public Administration", "Geology & Mining")
            )
        ),
        NigerianUniversity(
            id = "bsu",
            name = "Benue State University",
            shortName = "BSU",
            state = "Benue",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, generalSciences, education,
                listOf("Urban & Regional Planning")
            )
        ),
        NigerianUniversity(
            id = "lasustech",
            name = "Lagos State University of Science & Tech",
            shortName = "LASUSTECH",
            state = "Lagos",
            type = UniversityType.STATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, environmental, agriculture,
                listOf("Accounting", "Banking & Finance", "Business Administration", "Mass Communication", "Biochemistry", "Microbiology", "Industrial Chemistry")
            )
        ),

        // Private Universities
        NigerianUniversity(
            id = "covenant",
            name = "Covenant University",
            shortName = "CU",
            state = "Ogun",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, socialManagement, environmental, generalSciences,
                listOf("Information & Communication Engineering", "Industrial Physics", "Management Information Systems", "Policy & Strategic Studies")
            )
        ),
        NigerianUniversity(
            id = "babcock",
            name = "Babcock University",
            shortName = "BU",
            state = "Ogun",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, generalSciences,
                listOf("Public Health", "Nutrition & Dietetics", "Information Resources Management", "Finance", "Marketing")
            )
        ),
        NigerianUniversity(
            id = "abuad",
            name = "Afe Babalola University",
            shortName = "ABUAD",
            state = "Ekiti",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, generalSciences, agriculture,
                listOf("Mechatronics Engineering", "Aeronautical & Astronautical Engineering", "Petroleum Engineering", "Biomedical Engineering")
            )
        ),
        NigerianUniversity(
            id = "landmark",
            name = "Landmark University",
            shortName = "LMU",
            state = "Kwara",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, techEngineering, agriculture, generalSciences, socialManagement,
                listOf("Chemical Engineering", "Mechatronics Engineering")
            )
        ),
        NigerianUniversity(
            id = "redeemers",
            name = "Redeemer's University",
            shortName = "RUN",
            state = "Osun",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, generalSciences,
                listOf("Civil Engineering", "Electrical & Electronics Engineering", "Mechanical Engineering", "Transport Management", "Tourism & Event Management")
            )
        ),
        NigerianUniversity(
            id = "nile",
            name = "Nile University of Nigeria",
            shortName = "NILE",
            state = "FCT Abuja",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw,
                listOf("Architecture", "Biotechnology", "Mechatronics Engineering", "Petroleum & Gas Engineering")
            )
        ),
        NigerianUniversity(
            id = "pau",
            name = "Pan-Atlantic University",
            shortName = "PAU",
            state = "Lagos",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = listOf(
                "Accounting",
                "Business Administration",
                "Computer Science",
                "Economics",
                "Finance",
                "Information Science & Media Studies",
                "Mass Communication",
                "Mechanical Engineering",
                "Electrical & Electronics Engineering",
                "Software Engineering",
                "Data Science"
            ).sorted()
        ),
        NigerianUniversity(
            id = "bowen",
            name = "Bowen University",
            shortName = "BOWEN",
            state = "Osun",
            type = UniversityType.PRIVATE,
            defaultScale = 5,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, medicalHealth, socialManagement, artsLaw, environmental, generalSciences, agriculture,
                listOf("Electrical & Electronics Engineering", "Mechatronics Engineering", "Industrial Relations & Personnel Management")
            )
        ),
        NigerianUniversity(
            id = "baze",
            name = "Baze University",
            shortName = "BAZE",
            state = "FCT Abuja",
            type = UniversityType.PRIVATE,
            defaultScale = 4,
            defaultSemesterStyle = 0,
            departments = merge(
                computingSuite, engineeringCore, medicalHealth, socialManagement, artsLaw, environmental,
                listOf("Aviation Management", "Hospitality & Tourism Management")
            )
        )
    ).sortedBy { it.name }

    fun findById(id: String): NigerianUniversity? = universities.firstOrNull { it.id == id }

    val availableLevels = listOf(100, 200, 300, 400, 500, 600)

    fun levelLabel(level: Int): String = "${level}L"

    fun partLabel(level: Int): String = "Part ${level / 100}"

    fun fullLevelLabel(level: Int): String = "${level}L (Part ${level / 100})"

    fun semesterLabel(semester: Int, style: Int): String = when {
        style == 1 && semester == 1 -> "Harmattan Sem"
        style == 1 && semester == 2 -> "Rain Sem"
        semester == 1 -> "1st Semester"
        else -> "2nd Semester"
    }

    fun shortSemesterLabel(semester: Int, style: Int): String = when {
        style == 1 && semester == 1 -> "Harmattan"
        style == 1 && semester == 2 -> "Rain"
        semester == 1 -> "1st Sem"
        else -> "2nd Sem"
    }
}
