package com.example.engine

import com.example.model.SimId
import com.example.model.Subject

data class UnitCinemaChapter(
    val simId: SimId,
    val stepTitleEn: String,
    val stepTitleHi: String,
    val formula: String,
    val gurujiLineEn: String,
    val gurujiLineHi: String
)

data class UnitCinemaSaga(
    val id: String,
    val subject: Subject,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val ncertNotesEn: String,
    val ncertNotesHi: String,
    val chapters: List<UnitCinemaChapter>
)

object UnitCinemaCatalog {
    val sagas: List<UnitCinemaSaga> = listOf(
        UnitCinemaSaga(
            id = "mech_saga",
            subject = Subject.PHYSICS,
            titleEn = "Mechanics Saga: Motion to Rolling",
            titleHi = "यांत्रिकी गाथा: प्रक्षेप्य से लोटनिक गति",
            subtitleEn = "4-part Bharat Guruji movie connecting Kinematics, Friction, Pulleys & Rigid Body Rolling",
            subtitleHi = "भारत गुरुजी की 4-भाग की फिल्म: प्रक्षेप्य, घर्षण, घिरनी व लोटनिक गति",
            ncertNotesEn = "NCERT Class 11 Ch. 4, 5 & 7: Resolve vectors first, apply F = ma along motion, compare tan θ with μ, and conserve angular momentum about the contact point for rolling + slipping.",
            ncertNotesHi = "NCERT कक्षा 11 अध्याय 4, 5 व 7: पहले सदिश घटक तोड़ें, गति के अनुदिश F = ma लगाएँ, tan θ व μ की तुलना करें और लोटनिक संक्रमण में संपर्क बिंदु के परितः कोणीय संवेग संरक्षित रखें।",
            chapters = listOf(
                UnitCinemaChapter(SimId.PROJECTILE, "1. 2D Launch & Gravity", "1. प्रक्षेप्य पथ व गुरुत्व", "R = u² sin(2θ) / g", "Split launch into calm horizontal glide + free-fall!", "क्षैतिज गति एकसमान रहती है और ऊर्ध्वाधर गुरुत्व से चलती है!"),
                UnitCinemaChapter(SimId.INCLINED_PLANE, "2. Ramp Friction Battle", "2. आनत तल घर्षण युद्ध", "a = g(sinθ − μcosθ)", "Check if ramp gravity beats static grip μN!", "देखो क्या mg sinθ स्थैतिक घर्षण μN को हरा पाता है!"),
                UnitCinemaChapter(SimId.PULLEY_SYSTEM, "3. Atwood Constraint", "3. घिरनी व तनाव बल", "a = (m₂−m₁)g / (m₁+m₂)", "One rope links both masses with shared acceleration.", "एक ही डोरी दोनों द्रव्यमानों को समान त्वरण देती है।"),
                UnitCinemaChapter(SimId.ROLLING_SLIPPING_3D, "4. Pure Rolling Climax", "4. शुद्ध लोटनिक निष्कर्ष", "v = (v₀ + kω₀R) / (1+k)", "Friction stops acting the instant v equals ωR!", "v = ωR होते ही घर्षण शांत हो जाता है!")
            )
        ),
        UnitCinemaSaga(
            id = "em_optics_saga",
            subject = Subject.PHYSICS,
            titleEn = "Electrodynamics & Optics Saga",
            titleHi = "विद्युतगतिकी व प्रकाशिकी गाथा",
            subtitleEn = "From dipole fields & circuits to lenses and interference ripples",
            subtitleHi = "द्विध्रुव क्षेत्र से लेंस व व्यतिकरण तरंगों तक",
            ncertNotesEn = "NCERT Class 12 Ch. 1, 3, 6 & 9: Electric dipole torque τ = pE sinθ aligns with field; lens formula 1/f = 1/v − 1/u obeys Cartesian signs.",
            ncertNotesHi = "NCERT कक्षा 12 अध्याय 1, 3, 6 व 9: द्विध्रुव आघूर्ण τ = pE sinθ क्षेत्र के अनुदिश संरेखित होता है; लेंस सूत्र 1/f = 1/v − 1/u चिह्न परिपाटी पर आधारित है।",
            chapters = listOf(
                UnitCinemaChapter(SimId.ELECTRIC_DIPOLE, "1. Dipole Torque Dance", "1. विद्युत द्विध्रुव बलआघूर्ण", "τ = pE sinθ", "Opposing charges twist the dipole straight into E!", "विपरीत आवेश द्विध्रुव को क्षेत्र दिशा में घुमा देते हैं!"),
                UnitCinemaChapter(SimId.RAY_OPTICS_3D, "2. Lens Convergence", "2. लेंस अभिसरण", "1/f = 1/v − 1/u", "Object at 2F gives equal-size inverted real image!", "2F पर वस्तु रखने से बराबर वास्तविक प्रतिबिंब बनता है!")
            )
        ),
        UnitCinemaSaga(
            id = "org_chem_saga",
            subject = Subject.CHEMISTRY,
            titleEn = "Organic Mechanism Journey",
            titleHi = "कार्बनिक अभिक्रिया यात्रा",
            subtitleEn = "3D shapes → Backside SN2 attack → Conformers → Salt colors",
            subtitleHi = "3D आकृति → SN2 पृष्ठ आक्रमण → संरूपण → अवक्षेप रंग",
            ncertNotesEn = "NCERT Class 11 & 12 Organic & Coordination: Lone pair repulsion bends molecules; SN2 inverts stereochemistry in 1 step; Anti (180°) staggered conformers minimize strain.",
            ncertNotesHi = "NCERT कक्षा 11 व 12: एकाकी युग्म प्रतिकर्षण से अणु मुड़ते हैं; SN2 एक पद में विन्यास उलट देता है; एंटाई (180°) संरूपण सबसे स्थायी है।",
            chapters = listOf(
                UnitCinemaChapter(SimId.VSEPR_SHAPES, "1. Electron Geometry", "1. इलेक्ट्रॉन ज्यामिति", "LP-LP > LP-BP > BP-BP", "Lone pairs push harder and compress bond angles!", "एकाकी युग्म अधिक प्रतिकर्षण कर बंध कोण घटाते हैं!"),
                UnitCinemaChapter(SimId.SN2_MECHANISM, "2. 180° Walden Inversion", "2. 180° वाल्डेन व्युत्क्रमण", "Rate = k[R-X][Nu⁻]", "Nucleophile flips the umbrella in one smooth step!", "नाभिकस्नेही छाते को एक पद में पलट देता है!"),
                UnitCinemaChapter(SimId.NEWMAN_CONFORMERS_3D, "3. Torsional Rotation", "3. ऐंठन तनाव घूर्णन", "E(θ) = 6.25(1+cos3θ)", "180° Anti beats 0° Eclipsed by 12.5 kJ/mol!", "180° एंटाई संरूपण न्यूनतम ऊर्जा पर रहता है!"),
                UnitCinemaChapter(SimId.CRYSTAL_FIELD, "4. d-Orbital Splitting", "4. d-कक्षक विपाटन", "CFSE = (−0.4t₂g + 0.6e₉)Δ₀", "Strong ligands pair electrons & turn complex low-spin!", "प्रबल लिगैंड इलेक्ट्रॉन युग्मन कर देते हैं!")
            )
        ),
        UnitCinemaSaga(
            id = "maths_saga",
            subject = Subject.MATHEMATICS,
            titleEn = "Calculus & 3D Geometry Cinema",
            titleHi = "कलन व 3D ज्यामिति सिनेमा",
            subtitleEn = "See hills of Calculus, intersecting planes, conic morphing & Argand spirals",
            subtitleHi = "कलन की पहाड़ियाँ, समतल प्रतिच्छेदन, शांकव व अर्गांड घूर्णन",
            ncertNotesEn = "NCERT Class 11 & 12 Maths: Partial slopes vanish at extrema; intersecting planes share line vector n₁×n₂; eccentricity e unifies all conic sections; De Moivre rotates complex powers.",
            ncertNotesHi = "NCERT कक्षा 11 व 12 गणित: उच्चिष्ठ/निम्निष्ठ पर ढाल शून्य होती है; समतलों की रेखा n₁×n₂ होती है; उत्केंद्रता e सभी शांकवों को जोड़ती है।",
            chapters = listOf(
                UnitCinemaChapter(SimId.CALC_SURFACE_3D, "1. Surface Peaks & Volume", "1. पृष्ठ शिखर व आयतन", "V = π∫y²dx", "At every crest, both tangent slopes flatten to zero!", "हर शिखर पर दोनों स्पर्श ढाल शून्य होते हैं!"),
                UnitCinemaChapter(SimId.VECTOR_PLANES_3D, "2. Planes & Normal Line", "2. समतल व अभिलंब रेखा", "d = n₁ × n₂", "Where two flat planes cut, their normals point the line!", "जहाँ दो समतल कटते हैं, अभिलंब रेखा देते हैं!"),
                UnitCinemaChapter(SimId.CONIC_LOCUS_3D, "3. Morphing Conics (e)", "3. शांकव रूपांतरण (e)", "PF / PM = e", "Slide e from 0 to 1.5 and watch all 4 curves emerge!", "e को 0 से 1.5 बदलते ही चारों वक्र बनते हैं!"),
                UnitCinemaChapter(SimId.COMPLEX_ARGAND_3D, "4. Argand Plane Spin", "4. अर्गांड तल घूर्णन", "zⁿ = rⁿ ∠ (nθ)", "Every multiplication rotates the vector in 2D space!", "गुणा करना सदिश को कोण से घुमाने जैसा है!")
            )
        ),
        UnitCinemaSaga(
            id = "bio_saga",
            subject = Subject.BIOLOGY,
            titleEn = "Physiology & Molecular Genetics",
            titleHi = "शरीर क्रिया विज्ञान व आनुवंशिकी",
            subtitleEn = "Double-helix H-bonds, enzyme lock-key & rhythmic cardiac pumping",
            subtitleHi = "DNA द्वि-कुंडलिनी, एंजाइम सक्रियता व हृदय चक्र",
            ncertNotesEn = "NCERT Class 11 & 12 Biology: Chargaff's rule fixes A=T (2 H-bonds) and G≡C (3 H-bonds); enzymes lower activation energy; SA node paces cardiac systole & diastole.",
            ncertNotesHi = "NCERT कक्षा 11 व 12 जीव विज्ञान: चारगॉफ नियम A=T (2 H-बंध) व G≡C (3 H-बंध); एंजाइम सक्रियण ऊर्जा घटाते हैं; SA नोड हृदय धड़कन चलाता है।",
            chapters = listOf(
                UnitCinemaChapter(SimId.DNA_HELIX, "1. DNA H-Bond Ladder", "1. DNA हाइड्रोजन सीढ़ी", "H = 3(GC) + 2(AT)", "Higher GC% locks the double helix much tighter!", "अधिक GC% DNA को अधिक मजबूत बाँधता है!"),
                UnitCinemaChapter(SimId.ENZYME_DOCKING, "2. Lock-Key Catalysis", "2. एंजाइम-सब्सट्रेट बंध", "v = Vmax[S] / (Km+[S])", "Right substrate snaps into the active site groove!", "सही सब्सट्रेट सक्रिय स्थल में फिट बैठता है!"),
                UnitCinemaChapter(SimId.CARDIAC_CYCLE, "3. 0.8s Heartbeat Loop", "3. 0.8s हृदय चक्र", "CO = HR × SV", "Atrial systole fills ventricles before crisp ejection!", "अलिंद संकुचन के बाद निलय रक्त पंप करता है!")
            )
        )
    )
}
