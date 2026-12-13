package com.example.data

import com.example.data.model.AcademicTrack

data class SeedCourse(
    val id: String,
    val title: String,
    val code: String,
    val track: AcademicTrack,
    val instructor: String,
    val summary: String,
    val lessonCount: Long,
    val completedLessons: Long,
    val premium: Boolean,
    val enrolled: Boolean,
    val priceNgn: Long
)

data class SeedLectureNote(
    val id: String,
    val courseId: String,
    val courseTitle: String,
    val track: AcademicTrack,
    val title: String,
    val topic: String,
    val content: String,
    val keyFormula: String,
    val readMinutes: Long
)

data class SeedExamQuestion(
    val id: String,
    val track: AcademicTrack,
    val subject: String,
    val examBody: String,
    val year: Long,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Long,
    val explanation: String
)

object CampusCurriculumSeed {
    val courses: List<SeedCourse> = listOf(
        // JAMB Preparation
        SeedCourse(
            id = "course_jamb_eng",
            title = "UTME Use of English Mastery",
            code = "JMB-ENG101",
            track = AcademicTrack.JAMB,
            instructor = "Prof. Chinedu Nwosu",
            summary = "Comprehension strategies, lexis & structure, oral forms, and UTME essay register.",
            lessonCount = 14,
            completedLessons = 3,
            premium = false,
            enrolled = true,
            priceNgn = 0
        ),
        SeedCourse(
            id = "course_jamb_mth",
            title = "UTME Mathematics & Calculus Drills",
            code = "JMB-MTH102",
            track = AcademicTrack.JAMB,
            instructor = "Dr. Tunde Balogun",
            summary = "Number bases, surds, indices, differentiation, integration, and probability.",
            lessonCount = 16,
            completedLessons = 4,
            premium = false,
            enrolled = true,
            priceNgn = 0
        ),
        SeedCourse(
            id = "course_jamb_phy",
            title = "UTME Physics Intensive",
            code = "JMB-PHY103",
            track = AcademicTrack.JAMB,
            instructor = "Engr. Amina Bello",
            summary = "Mechanics, waves, optics, electricity, and modern atomic physics.",
            lessonCount = 12,
            completedLessons = 2,
            premium = false,
            enrolled = false,
            priceNgn = 0
        ),
        // Secondary School Lessons
        SeedCourse(
            id = "course_sec_bio",
            title = "SSS Biology & Genetics",
            code = "SSS-BIO201",
            track = AcademicTrack.SECONDARY,
            instructor = "Mrs. Folake Adeyemi",
            summary = "Cell biology, Mendelian inheritance, ecology, and human physiology for WAEC.",
            lessonCount = 15,
            completedLessons = 5,
            premium = false,
            enrolled = true,
            priceNgn = 0
        ),
        SeedCourse(
            id = "course_sec_chm",
            title = "SSS Chemistry & Stoichiometry",
            code = "SSS-CHM202",
            track = AcademicTrack.SECONDARY,
            instructor = "Mr. Ibrahim Danjuma",
            summary = "Mole concept, chemical bonding, equilibrium, acids/bases, and organic chemistry.",
            lessonCount = 14,
            completedLessons = 1,
            premium = false,
            enrolled = false,
            priceNgn = 0
        ),
        // University Courses
        SeedCourse(
            id = "course_uni_dsa",
            title = "Data Structures & Algorithms",
            code = "CSC-201",
            track = AcademicTrack.UNIVERSITY,
            instructor = "Dr. Kemi Olatunji",
            summary = "Asymptotic complexity, linked lists, trees, hash tables, graphs, and dynamic programming.",
            lessonCount = 12,
            completedLessons = 3,
            premium = false,
            enrolled = true,
            priceNgn = 0
        ),
        SeedCourse(
            id = "course_uni_la",
            title = "Linear Algebra & Differential Eq.",
            code = "MTH-202",
            track = AcademicTrack.UNIVERSITY,
            instructor = "Prof. Samuel Eze",
            summary = "Vector spaces, eigenvalues, diagonalization, Laplace transforms, and ODEs.",
            lessonCount = 10,
            completedLessons = 2,
            premium = false,
            enrolled = false,
            priceNgn = 0
        ),
        // Engineering Tutorials
        SeedCourse(
            id = "course_eng_thermo",
            title = "Engineering Thermodynamics",
            code = "MEC-301",
            track = AcademicTrack.ENGINEERING,
            instructor = "Engr. Musa Abdullahi",
            summary = "Laws of thermodynamics, Rankine & Brayton cycles, entropy, and nozzle flow.",
            lessonCount = 10,
            completedLessons = 2,
            premium = false,
            enrolled = true,
            priceNgn = 0
        ),
        SeedCourse(
            id = "course_eng_circuits",
            title = "Circuit Analysis & Network Theory",
            code = "EEE-204",
            track = AcademicTrack.ENGINEERING,
            instructor = "Engr. Ngozi Uche",
            summary = "Kirchhoff's laws, Thevenin/Norton equivalents, AC phasors, and resonance.",
            lessonCount = 11,
            completedLessons = 4,
            premium = false,
            enrolled = true,
            priceNgn = 0
        ),
        SeedCourse(
            id = "course_eng_struct",
            title = "Mechanics of Materials & Beams",
            code = "CVE-302",
            track = AcademicTrack.ENGINEERING,
            instructor = "Engr. Dapo Fashola",
            summary = "Stress-strain relations, shear force & bending moment diagrams, torsion, and buckling.",
            lessonCount = 9,
            completedLessons = 0,
            premium = false,
            enrolled = false,
            priceNgn = 0
        ),
        // Premium Courses
        SeedCourse(
            id = "course_prem_jamb",
            title = "JAMB 320+ Distinction Bootcamp",
            code = "PRO-UTME",
            track = AcademicTrack.PREMIUM,
            instructor = "Campus Academy Faculty",
            summary = "Live solved past question marathons, speed-math shortcuts, and 20 timed CBT simulations.",
            lessonCount = 24,
            completedLessons = 0,
            premium = true,
            enrolled = false,
            priceNgn = 15000
        ),
        SeedCourse(
            id = "course_prem_eng",
            title = "Engineering Calculus & Signals Pro",
            code = "PRO-ENG",
            track = AcademicTrack.PREMIUM,
            instructor = "Dr. Emeka Okoro",
            summary = "Fourier series, PDEs, control systems stability, and step-by-step university exam sheets.",
            lessonCount = 18,
            completedLessons = 0,
            premium = true,
            enrolled = false,
            priceNgn = 22500
        ),
        SeedCourse(
            id = "course_prem_waec",
            title = "WAEC & Post-UTME Science Lab",
            code = "PRO-SCI",
            track = AcademicTrack.PREMIUM,
            instructor = "Dr. Zainab Lawal",
            summary = "Titration calculations, physics practicals, and high-yield essays with examiner rubrics.",
            lessonCount = 16,
            completedLessons = 0,
            premium = true,
            enrolled = false,
            priceNgn = 12000
        )
    )

    val notes: List<SeedLectureNote> = listOf(
        SeedLectureNote(
            id = "note_jamb_eng_1",
            courseId = "course_jamb_eng",
            courseTitle = "UTME Use of English Mastery",
            track = AcademicTrack.JAMB,
            title = "Concord & Agreement Rules",
            topic = "Lexis & Structure",
            content = "In JAMB Use of English, subject-verb agreement is tested frequently with intervening phrases. Always identify the true head noun before phrases introduced by 'as well as', 'together with', or 'along with'. Singular collective nouns take singular verbs when acting as a unit.",
            keyFormula = "Neither A nor B -> verb agrees with B (closest subject)",
            readMinutes = 6
        ),
        SeedLectureNote(
            id = "note_jamb_mth_1",
            courseId = "course_jamb_mth",
            courseTitle = "UTME Mathematics & Calculus Drills",
            track = AcademicTrack.JAMB,
            title = "Differentiation & Turning Points",
            topic = "Calculus",
            content = "To locate stationary points of y = f(x), set the first derivative dy/dx = 0 and solve for x. Determine whether the point is a minimum or maximum using the second derivative test: if d2y/dx2 > 0, the point is a local minimum; if d2y/dx2 < 0, it is a local maximum.",
            keyFormula = "d/dx (x^n) = n * x^(n-1) | Stationary: dy/dx = 0",
            readMinutes = 8
        ),
        SeedLectureNote(
            id = "note_sec_bio_1",
            courseId = "course_sec_bio",
            courseTitle = "SSS Biology & Genetics",
            track = AcademicTrack.SECONDARY,
            title = "Mitosis vs Meiosis & Gametogenesis",
            topic = "Cell Division",
            content = "Mitosis produces two genetically identical diploid daughter cells for growth and tissue repair. Meiosis occurs in reproductive organs to produce four haploid gametes, introducing genetic variation through crossing over at prophase I and independent assortment.",
            keyFormula = "Mitosis: 2n -> 2 x (2n) | Meiosis: 2n -> 4 x (n)",
            readMinutes = 7
        ),
        SeedLectureNote(
            id = "note_sec_chm_1",
            courseId = "course_sec_chm",
            courseTitle = "SSS Chemistry & Stoichiometry",
            track = AcademicTrack.SECONDARY,
            title = "Molarity & Acid-Base Titration",
            topic = "Volumetric Analysis",
            content = "Titration determines the unknown concentration of an acid or base using a standard solution. Balance the neutralization equation first to obtain the mole ratio nA : nB before substituting into the volumetric relationship.",
            keyFormula = "(C_A * V_A) / (C_B * V_B) = n_A / n_B",
            readMinutes = 9
        ),
        SeedLectureNote(
            id = "note_uni_dsa_1",
            courseId = "course_uni_dsa",
            courseTitle = "Data Structures & Algorithms",
            track = AcademicTrack.UNIVERSITY,
            title = "Asymptotic Analysis & Big-O",
            topic = "Algorithm Complexity",
            content = "Big-O notation expresses the upper bound of an algorithm's growth rate as input size n approaches infinity. Binary search divides the search space in half each step (O(log n)), whereas comparison sorting lower bound is O(n log n) for Merge Sort and Heap Sort.",
            keyFormula = "T(n) = 2T(n/2) + O(n) => O(n log n)",
            readMinutes = 10
        ),
        SeedLectureNote(
            id = "note_uni_la_1",
            courseId = "course_uni_la",
            courseTitle = "Linear Algebra & Differential Eq.",
            track = AcademicTrack.UNIVERSITY,
            title = "Eigenvalues & Characteristic Equations",
            topic = "Matrix Algebra",
            content = "An eigenvector v of square matrix A satisfies Av = lambda * v for scalar eigenvalue lambda. Compute eigenvalues by setting det(A - lambda * I) = 0, then substitute each root back into (A - lambda * I)v = 0 to find the eigenspace basis.",
            keyFormula = "det(A - lambda * I) = 0",
            readMinutes = 11
        ),
        SeedLectureNote(
            id = "note_eng_thermo_1",
            courseId = "course_eng_thermo",
            courseTitle = "Engineering Thermodynamics",
            track = AcademicTrack.ENGINEERING,
            title = "First Law for Steady-Flow Devices",
            topic = "Control Volumes",
            content = "For steady-state steady-flow devices such as turbines, compressors, and nozzles, mass flow rate entering equals mass flow rate leaving. Account for enthalpy change, kinetic energy, potential energy, heat transfer, and shaft work across control surfaces.",
            keyFormula = "Q_dot - W_dot = m_dot * [(h2 - h1) + (V2^2 - V1^2)/2 + g(z2 - z1)]",
            readMinutes = 12
        ),
        SeedLectureNote(
            id = "note_eng_circuits_1",
            courseId = "course_eng_circuits",
            courseTitle = "Circuit Analysis & Network Theory",
            track = AcademicTrack.ENGINEERING,
            title = "Thevenin Equivalent & Max Power Transfer",
            topic = "Network Theorems",
            content = "Any linear two-terminal network can be replaced by an equivalent voltage source Vth in series with resistance Rth. Maximum power is delivered to a resistive load RL when RL equals Rth, yielding Pmax = Vth^2 / (4 * Rth).",
            keyFormula = "P_max = V_th^2 / (4 * R_th) when R_L = R_th",
            readMinutes = 10
        ),
        SeedLectureNote(
            id = "note_prem_jamb_1",
            courseId = "course_prem_jamb",
            courseTitle = "JAMB 320+ Distinction Bootcamp",
            track = AcademicTrack.PREMIUM,
            title = "90-Second UTME Pacing Blueprint",
            topic = "Exam Strategy",
            content = "Allocate 35 minutes to Use of English (60 questions) and 28 minutes each to your remaining three subjects. Flag calculation-heavy items on the first pass, secure all conceptual marks first, and reserve 8 minutes for verification.",
            keyFormula = "Target Pace: 45s/item (English) | 60s/item (Calculations)",
            readMinutes = 7
        )
    )

    val questions: List<SeedExamQuestion> = listOf(
        SeedExamQuestion(
            id = "q_jamb_phy_1",
            track = AcademicTrack.JAMB,
            subject = "Physics",
            examBody = "JAMB UTME",
            year = 2023,
            prompt = "A car accelerates uniformly from rest at 4 m/s^2 for 5 seconds. What distance does it cover during this interval?",
            options = listOf("20 m", "40 m", "50 m", "100 m"),
            correctIndex = 2,
            explanation = "Using s = ut + 0.5*a*t^2 with u = 0, a = 4, t = 5: s = 0.5 * 4 * 25 = 50 m."
        ),
        SeedExamQuestion(
            id = "q_jamb_mth_1",
            track = AcademicTrack.JAMB,
            subject = "Mathematics",
            examBody = "JAMB UTME",
            year = 2024,
            prompt = "Find the derivative of y = 3x^4 - 5x^2 + 7 with respect to x.",
            options = listOf("12x^3 - 10x", "12x^3 - 5x", "3x^3 - 10x", "12x^4 - 10x"),
            correctIndex = 0,
            explanation = "Applying the power rule term by term: d/dx(3x^4) = 12x^3, d/dx(-5x^2) = -10x, and derivative of constant 7 is 0."
        ),
        SeedExamQuestion(
            id = "q_jamb_eng_1",
            track = AcademicTrack.JAMB,
            subject = "Use of English",
            examBody = "JAMB UTME",
            year = 2022,
            prompt = "Choose the option that best completes the sentence: Neither the lecturer nor the students ___ present at the seminar.",
            options = listOf("was", "were", "is", "has been"),
            correctIndex = 1,
            explanation = "With 'neither...nor', the verb agrees with the nearer subject ('the students', plural), so 'were' is correct."
        ),
        SeedExamQuestion(
            id = "q_sec_bio_1",
            track = AcademicTrack.SECONDARY,
            subject = "Biology",
            examBody = "WAEC SSCE",
            year = 2023,
            prompt = "Which organelle is primarily responsible for ATP synthesis during aerobic cellular respiration?",
            options = listOf("Golgi apparatus", "Ribosome", "Mitochondrion", "Lysosome"),
            correctIndex = 2,
            explanation = "The mitochondrion hosts the Krebs cycle and oxidative phosphorylation to generate ATP."
        ),
        SeedExamQuestion(
            id = "q_sec_chm_1",
            track = AcademicTrack.SECONDARY,
            subject = "Chemistry",
            examBody = "WAEC SSCE",
            year = 2022,
            prompt = "What is the pH of a 0.001 M aqueous solution of HCl, assuming complete ionization?",
            options = listOf("1", "2", "3", "4"),
            correctIndex = 2,
            explanation = "HCl is a strong monoprotic acid: [H+] = 10^-3 M, so pH = -log10(10^-3) = 3."
        ),
        SeedExamQuestion(
            id = "q_uni_dsa_1",
            track = AcademicTrack.UNIVERSITY,
            subject = "Computer Science",
            examBody = "UNI 200L",
            year = 2024,
            prompt = "Which data structure guarantees O(1) average time complexity for lookup, insertion, and deletion?",
            options = listOf("Binary Search Tree", "Hash Table", "Singly Linked List", "Min Heap"),
            correctIndex = 1,
            explanation = "A well-sized hash table with a uniform hash function achieves O(1) expected time for lookup, insert, and delete."
        ),
        SeedExamQuestion(
            id = "q_eng_thermo_1",
            track = AcademicTrack.ENGINEERING,
            subject = "Thermodynamics",
            examBody = "ENG 300L",
            year = 2023,
            prompt = "In an ideal Carnot heat engine operating between reservoirs at 600 K and 300 K, what is the thermal efficiency?",
            options = listOf("25%", "50%", "66.7%", "75%"),
            correctIndex = 1,
            explanation = "Carnot efficiency eta = 1 - (T_C / T_H) = 1 - (300 / 600) = 0.50 = 50%."
        ),
        SeedExamQuestion(
            id = "q_eng_circuit_1",
            track = AcademicTrack.ENGINEERING,
            subject = "Electrical Circuits",
            examBody = "ENG 200L",
            year = 2024,
            prompt = "A Thevenin source has V_th = 24 V and R_th = 6 ohms. What is the maximum power deliverable to a matched resistive load?",
            options = listOf("12 W", "24 W", "48 W", "96 W"),
            correctIndex = 1,
            explanation = "Maximum power occurs when R_L = R_th = 6 ohms: P_max = V_th^2 / (4 * R_th) = 576 / 24 = 24 W."
        )
    )
}
