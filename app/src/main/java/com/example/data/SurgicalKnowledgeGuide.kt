package com.example.data

data class SurgicalGuide(
    val diagnosisName: String,
    val textbookReferences: List<String>,
    val furtherEvaluation: List<String>,
    val clinicalScoresAndCriteria: List<String>,
    val operativeSteps: List<String>,
    val juniorResidentPearls: List<String>
)

object SurgicalKnowledgeGuide {

    fun getGuideForDiagnosis(diagnosis: String): SurgicalGuide {
        val d = diagnosis.lowercase()
        return when {
            d.contains("appendic") -> acuteAppendicitisGuide
            d.contains("cholecyst") || d.contains("gallbladder") || d.contains("cholelith") -> acuteCholecystitisGuide
            d.contains("hernia") -> inguinalHerniaGuide
            d.contains("abscess") || d.contains("boil") || d.contains("cellulitis") -> cutaneousAbscessGuide
            d.contains("perforat") || d.contains("peptic ulcer") || d.contains("peritonitis") -> perforatedUlcerGuide
            d.contains("obstruct") || d.contains("bowel") || d.contains("ileus") -> intestinalObstructionGuide
            else -> defaultSurgicalGuide(diagnosis)
        }
    }

    private val acuteAppendicitisGuide = SurgicalGuide(
        diagnosisName = "Acute Appendicitis",
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Chapter 72: The Appendiceal System (pp. 1320–1335)",
            "Sabiston Textbook of Surgery (21st Ed) – Chapter 51: The Appendix & Acute Appendicitis",
            "Maingot's Abdominal Operations (13th Ed) – Chapter 30: Laparoscopic vs Open Appendectomy"
        ),
        furtherEvaluation = listOf(
            "USG Abdomen & Pelvis: Look for non-compressible, aperistaltic blind-ending tubular structure >6 mm outer diameter, target sign, appendicolith, periappendiceal fat stranding or localized fluid.",
            "Complete Blood Count (CBC): Leukocytosis (TC >10,000 /cu.mm with neutrophilia >75%) is present in >80% of cases.",
            "C-Reactive Protein (CRP): Raised CRP combined with leukocytosis yields >92% sensitivity.",
            "CECT Abdomen & Pelvis: Indicated in diagnostic uncertainty, obese patients, elderly, or suspected appendiceal mass/abscess.",
            "Urine Routine: To rule out right ureteric calculus or Urinary Tract Infection (UTI)."
        ),
        clinicalScoresAndCriteria = listOf(
            "Alvarado Score (MANTRELS): Migration of pain (1), Anorexia (1), Nausea/Vomiting (1), Tenderness RIF (2), Rebound tenderness (1), Elevated temp ≥37.3°C (1), Leukocytosis >10,000 (2), Shift to left (1). Total 10. [Score ≥7 indicates high probability of appendicitis]",
            "AIR Score (Appendicitis Inflammatory Response): Incorporates CRP, WBC count, rebound tenderness, and temperature for tiered risk stratification."
        ),
        operativeSteps = listOf(
            "Position & Anesthesia: General Anesthesia / Spinal Anesthesia. Supine position with head down (Trendelenburg).",
            "Incision (Open): Gridiron incision at McBurney's point (1/3rd distance from ASIS to umbilicus) or Lanz transverse skin crease incision.",
            "Abdominal Wall Entry: Split External Oblique aponeurosis along muscle fibers. Split Internal Oblique and Transversus Abdominis in fiber direction (Gridiron method). Pick and open Parietal Peritoneum between hemostats.",
            "Identification of Appendix: Deliver Cecum into wound. Trace the anterior Taenia Coli inferiorly; all three taeniae converge precisely at the base of the appendix.",
            "Mesoappendix Dissection: Windows created in mesoappendix near appendiceal base. Ligate Appendiceal Artery using 2-0 Silk or Vicryl.",
            "Appendectomy: Crush base with artery forceps, ligate crushed groove with 2-0 Chromic Catgut or Vicryl. Place hemostat 5mm distal and divide appendix.",
            "Stump Management: Disinfect stump with Betadine. Invaginate stump with purse-string suture or Z-suture in cecal wall (optional).",
            "Closure: Wash RIF pouch with saline. Close peritoneum with 2-0 Vicryl continuous. Reapproximate muscle layers and External Oblique aponeurosis with Vicryl. Skin closure with interrupted 3-0 Ethilon / Monocryl."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: Retrocecal appendix (65% of cases) may present without marked anterior abdominal rigidity; check for positive Psoas sign (pain on passive hip extension).",
            "JR Pearl 2: If the appendix appears normal on exploration, ALWAYS examine the distal 2 feet (60 cm) of ileum to rule out Meckel's Diverticulitis, mesenteric adenitis, or Crohn's disease.",
            "JR Pearl 3: Never ligate the mesoappendix en masse; ligate in small vascular bites to prevent post-op slipped ligature hematoma."
        )
    )

    private val acuteCholecystitisGuide = SurgicalGuide(
        diagnosisName = "Acute Cholecystitis / Cholelithiasis",
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Chapter 69: Gallbladder and Bile Ducts",
            "Sabiston Textbook of Surgery (21st Ed) – Chapter 54: Biliary System & Laparoscopic Cholecystectomy",
            "Schwartz's Principles of Surgery (11th Ed) – Chapter 32: Gallbladder and Extrahepatic Biliary System"
        ),
        furtherEvaluation = listOf(
            "USG Abdomen (Gold Standard): GB wall thickening (>4 mm), pericholecystic fluid collection, sonographic Murphy's sign (+), impacted gallstone in neck/cystic duct.",
            "Liver Function Test (LFT): Check Serum Bilirubin (Total/Direct), Alkaline Phosphatase (ALP), SGOT, SGPT. Marked ALP/Bilirubin elevation suggests Choledocholithiasis or Mirizzi Syndrome.",
            "MRCP (Magnetic Resonance Cholangiopancreatography): Indicated if CBD diameter >6 mm, elevated bilirubin (>1.8 mg/dL), or suspected CBD stones.",
            "CBC & Renal Profile: Leukocytosis, Urea/Creatinine to assess pre-op hydration status."
        ),
        clinicalScoresAndCriteria = listOf(
            "Tokyo Guidelines 2018 (TG18) Diagnostic Criteria: A. Local signs of inflammation (Murphy's sign, RUQ pain/tenderness). B. Systemic signs (Fever, WBC, CRP). C. Imaging findings characteristic of acute cholecystitis. [A + B + C = Definite Diagnosis]",
            "TG18 Severity Grading: Grade I (Mild - Healthy patient), Grade II (Moderate - WBC >18,000, palpable mass, symptoms >72h), Grade III (Severe - Organ dysfunction)."
        ),
        operativeSteps = listOf(
            "Laparoscopic Cholecystectomy (Four-Port Technique): 10mm Umbilical Camera Port (Hasson/Veress), 10mm Epigastric Port, two 5mm Right Subcostal Ports.",
            "Fundal Retraction: Grasp GB fundus with subcostal grasper and retract superiorly over liver edge to expose Calot's triangle.",
            "Critical Safety View (CSV of Strasberg) - MANDATORY: Dissect Fat & Fibrous tissue from Calot's triangle until 1) Calot's triangle cleared, 2) Lower 1/3rd of GB dissected off cystic plate, 3) ONLY two structures (Cystic Duct & Cystic Artery) enter GB.",
            "Clipping & Division: Double clip proximally, single clip distally on Cystic Duct and Cystic Artery using titanium clips, divide with scissors.",
            "Dissection off Liver Bed: Hook cautery dissection in avascular plane between GB serosa and liver bed (cystic plate). Achieve meticulous hemostasis.",
            "Extraction: Retrieve GB via Epigastric/Umbilical port using an Endobag to prevent port site infection or stone spillage."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: Never divide any structure until the Critical Safety View (CSV) of Strasberg is completely established to avoid Bile Duct Injury (BDI).",
            "JR Pearl 2: Beware of Rouviere's Sulcus on the liver underside; dissect strictly anterior and superior to the sulcus line.",
            "JR Pearl 3: In severe inflammation where Calot's triangle cannot be safely dissected, perform Subtotal Cholecystectomy (fenestrating/reconstituting) to protect the CBD."
        )
    )

    private val inguinalHerniaGuide = SurgicalGuide(
        diagnosisName = "Inguinal Hernia (Direct / Indirect)",
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Chapter 62: Hernias, Umbilicus and Abdominal Wall",
            "Sabiston Textbook of Surgery (21st Ed) – Chapter 44: Abdominal Wall Hernias & Lichtenstein Mesh Repair",
            "Farquharson's Textbook of Operative General Surgery (10th Ed) – Chapter 16: Operations for Groin Hernia"
        ),
        furtherEvaluation = listOf(
            "Clinical Examination: Deep Ring Occlusion Test (Finger placed 1.25 cm above midpoint of inguinal ligament; if swelling controlled = Indirect, if recurs = Direct). Zieman's 3-Finger Test.",
            "USG Groin: Evaluates defect size, contents (omentum vs intestine), peristalsis, posterior wall weakness, reducibility, and strangulation.",
            "Pre-Op Systemic Workup: Screen for chronic cough (COPD), bladder outlet obstruction (BPH / Stricture), chronic constipation, or heavy lifting (factors increasing intra-abdominal pressure).",
            "ECG, CXR, Serum Creatinine, Urine Routine."
        ),
        clinicalScoresAndCriteria = listOf(
            "Nyhus Classification: Type I (Indirect, normal ring), Type II (Indirect, dilated ring), Type IIIa (Direct hernia), Type IIIb (Indirect with floor weakness / Pantaloon), Type IIIc (Femoral hernia), Type IV (Recurrent hernia).",
            "European Hernia Society (EHS) Classification: Primary vs Recurrent, L (Lateral/Indirect), M (Medial/Direct), F (Femoral), Size 1 (<1 finger), 2 (1-2 fingers), 3 (>3 fingers)."
        ),
        operativeSteps = listOf(
            "Lichtenstein Tension-Free Mesh Repair: Skin incision 2 cm above & parallel to medial 2/3rd of inguinal ligament.",
            "Opening Canal: Incise External Oblique Aponeurosis along muscle fibers starting from external ring. Identify and preserve Ilioinguinal Nerve.",
            "Cord Mobilization: Mobilize Spermatic Cord at pubic tubercle using a penrose drain / tape.",
            "Hernia Sac Dissection: Indirect sac lies anteromedial to cord structures. Dissect sac up to deep ring. Open sac, inspect contents, reduce contents, transfix base with 2-0 Vicryl (Herniotomy). Direct sac (in Hesselbach's triangle) is inverted with a tobacco pouch or plicated.",
            "Mesh Placement: 7x15 cm Polypropylene Mesh placed over posterior wall. Medial end rounded and sutured to Pubic Tubercle over periosteum with continuous 2-0/3-0 Polypropylene suture.",
            "Suturing Mesh: Inferior margin sutured to rolled edge of Inguinal Ligament. Superior margin sutured to Conjoined Tendon with interrupted polypropylene stitches.",
            "Lateral Keyhole: Create notch in mesh laterally for cord pass; cross tails behind cord and suture to inguinal ligament.",
            "Closure: Reapproximate External Oblique aponeurosis, subcutaneous tissue, skin."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: Always preserve the Ilioinguinal, Iliohypogastric, and Genitofemoral (genital branch) nerves to prevent chronic postoperative groin pain (inguinodynia).",
            "JR Pearl 2: Over-tightening sutures at the pubic tubercle or conjoined tendon causes nerve entrapment or periostitis.",
            "JR Pearl 3: Inspect for a 'Pantaloon' hernia (combined direct and indirect sac on either side of inferior epigastric vessels)!"
        )
    )

    private val cutaneousAbscessGuide = SurgicalGuide(
        diagnosisName = "Cutaneous / Subcutaneous Abscess",
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Chapter 5: Wound Healing & Surgical Infections",
            "Farquharson's Textbook of Operative General Surgery (10th Ed) – Chapter 1: Skin and Subcutaneous Lesions",
            "Sabiston Textbook of Surgery (21st Ed) – Chapter 6: Surgical Infections & Antibiotic Prophylaxis"
        ),
        furtherEvaluation = listOf(
            "High-Resolution Soft Tissue USG: Maps depth, fluid volume, communication with deeper facial planes, and identifies underlying retained foreign body or vascular pseudoaneurysm.",
            "Random Blood Sugar (RBS) & HbA1c: Mandatory evaluation as uncontrolled Diabetes Mellitus is the primary predisposing factor for necrotizing soft tissue infections.",
            "Pus Gram Stain & Aerobic/Anaerobic Culture: Guide targeted antibiotic coverage (MRSA, anaerobes).",
            "CBC & Serum Creatinine: Assess systemic inflammatory response / sepsis."
        ),
        clinicalScoresAndCriteria = listOf(
            "LRINEC Score (Laboratory Risk Indicator for Necrotizing Fasciitis): Evaluates CRP, WBC, Hb, Sodium, Creatinine, Glucose. Score ≥6 prompts urgent surgical exploration to rule out necrotizing soft tissue infection."
        ),
        operativeSteps = listOf(
            "Incision & Drainage (I&D) - Hilton's Method:",
            "Anesthesia: Local infiltration block or short General / Intravenous Anesthesia.",
            "Incision: Incise skin along Langer's cleavage lines over point of maximal fluctuance. Make incision wide enough to prevent premature skin edge closure.",
            "Evacuation: Evacuate purulent collection completely.",
            "Loculi Breakdown (Hilton's Method): Insert gloved index finger or closed sinus forceps into cavity and gently open blades in multiple directions to break down all septa/loculi without injuring deeper structures.",
            "Lavage: Copious irrigation with Normal Saline and 10% Povidone-Iodine solution.",
            "Packing: Pack cavity loosely with ribbon gauze soaked in Betadine to ensure continued dependent drainage and secondary intention healing.",
            "Post-Op Dressing: First pack change at 24-48 hours. Daily sitz bath/saline dressing."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: Never squeeze or compress an abscess wall aggressively; this forces septic emboli into surrounding lymphatics and venous channels.",
            "JR Pearl 2: Avoid tight packing of abscess cavity; over-packing causes tissue ischemia and delays granulation.",
            "JR Pearl 3: In perianal abscesses, always search for a fistulous tract or communication with sphincter mechanism (Goodsall's Rule)."
        )
    )

    private val perforatedUlcerGuide = SurgicalGuide(
        diagnosisName = "Perforated Peptic Ulcer / Peritonitis",
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Chapter 66: Stomach and Duodenum",
            "Maingot's Abdominal Operations (13th Ed) – Chapter 22: Peptic Ulcer Perforation & Omental Patching",
            "Sabiston Textbook of Surgery (21st Ed) – Chapter 47: Stomach & Emergency Ulcer Surgery"
        ),
        furtherEvaluation = listOf(
            "Erect Chest X-Ray / Abdomen X-Ray: Demonstration of free air under diaphragm (Pneumoperitoneum) seen in 75–80% of perforations.",
            "Serum Amylase & Lipase: Exclude acute necrotizing pancreatitis.",
            "Arterial Blood Gas (ABG): Assess lactic acidosis, metabolic acidosis, base deficit, and tissue hypoperfusion.",
            "Renal Profile & Electrolytes: Dehydration, hypokalemia, or prerenal azotemia secondary to third-space fluid sequestration.",
            "Immediate Resuscitation: Wide-bore IV access, crystalline fluid boluses, Foley catheterization, Nasogastric tube decompression, broad-spectrum IV antibiotics."
        ),
        clinicalScoresAndCriteria = listOf(
            "Boey Score for Perforated Ulcer Mortality: 1) Severe medical comorbidity, 2) Preoperative shock (SBP <90 mmHg), 3) Duration of perforation >24 hours. (0 criteria = 1% mortality, 3 criteria = 38% mortality).",
            "PULP Score (Peptic Ulcer Perforation Score): Predicts 30-day mortality based on age, ASA score, shock, liver cirrhosis, steroid use."
        ),
        operativeSteps = listOf(
            "Exploratory Laparotomy (Modified Graham Omental Patch Repair):",
            "Incision: Upper Midline Incision from Xiphoid process to Umbilicus.",
            "Peritoneal Entry & Culture: Open peritoneum carefully. Aspirate peritoneal exudate (bilious/purulent fluid) and send for Gram stain and culture/sensitivity.",
            "Identify Perforation: Perforation is most commonly located on the anterior wall of the first part of the duodenum (D1) or prepyloric region.",
            "Suturing (Graham's Patch): Place 3 interrupted 2-0 or 3-0 Silk / Vicryl sutures full-thickness across the perforation without tying them immediately.",
            "Omental Pedicle Graft: Mobilize a well-vascularized tongue of Greater Omentum (Cellan-Jones modification). Lay the omental graft over perforation.",
            "Tying Sutures: Gently tie the pre-placed sutures over the omental graft just enough to appose without strangulating the omentum.",
            "Peritoneal Wash: Perform thorough, warm Normal Saline peritoneal lavage (4 to 8 Liters) until irrigation fluid returns crystal clear.",
            "Drains & Closure: Place subhepatic (Right flank) and pelvic drains. Close abdominal wall with continuous 1-0 PDS loop suture."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: The key step in perforated ulcer repair is NOT tight suture closure of fragile ulcer edges, but placing a viable, tension-free vascularized omental patch.",
            "JR Pearl 2: Lavage, Lavage, Lavage! Thorough peritoneal toilet reduces intra-abdominal abscess formation far more effectively than antibiotics alone.",
            "JR Pearl 3: Post-op H. pylori eradication therapy must be initiated once oral intake resumes."
        )
    )

    private val intestinalObstructionGuide = SurgicalGuide(
        diagnosisName = "Intestinal Obstruction",
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Chapter 71: Intestinal Obstruction",
            "Sabiston Textbook of Surgery (21st Ed) – Chapter 49: Small Bowel Obstruction",
            "Maingot's Abdominal Operations (13th Ed) – Chapter 26: Management of Acute Intestinal Obstruction"
        ),
        furtherEvaluation = listOf(
            "Abdominal X-Rays (Supine & Erect): Look for dilated bowel loops (>3 cm small bowel, >6 cm colon, >9 cm cecum), step-ladder air-fluid levels (>3 fluid levels), absence of colorectal gas.",
            "CECT Abdomen & Pelvis with Oral/IV Contrast: Gold standard to establish transition point, etiology (adhesion, band, hernia, tumor, volvulus), and signs of bowel ischemia (bowel wall thickening, pneumatosis intestinalis, mesenteric venous gas).",
            "Serum Lactate & ABG: Elevated lactate indicates bowel ischemia or gangrene requiring emergency exploration.",
            "Electrolytes & RFT: Hypokalemia, metabolic alkalosis (from persistent vomiting), prerenal acute kidney injury."
        ),
        clinicalScoresAndCriteria = listOf(
            "Signs of Bowel Strangulation / Ischemia (Mandating Urgent Laparotomy): 1) Continuous non-colicky abdominal pain, 2) Fever (>38°C), 3) Tachycardia (>100 bpm), 4) Localized peritonitis / rebound tenderness, 5) Leukocytosis (>15,000) with metabolic acidosis."
        ),
        operativeSteps = listOf(
            "Exploratory Laparotomy for Intestinal Obstruction:",
            "Incision: Midline Laparotomy incision providing complete abdominal access.",
            "Bowel Run: Identify decompressed bowel in pelvis (ileocecal region) and run bowel proximally towards Treitz ligament until transition point is located.",
            "Relief of Cause: Divide band/adhesions (adhesiolysis), reduce internal/obstructed hernia, or derotate volvulus.",
            "Assessment of Bowel Viability: Evaluate 5 cardinal signs of bowel viability: 1) Normal pink/red color, 2) Active peristalsis, 3) Visible arterial pulsation in mesenteric arcades, 4) Shiny serosal surface, 5) Bleeding from cut edge.",
            "Viability Trial: If doubtful, wrap segment in warm saline pack with 100% O2 for 15 minutes. Re-evaluate.",
            "Resection & Anastomosis: Non-viable/gangrenous segment is resected with 5 cm healthy margins. End-to-end two-layer or single-layer hand-sewn anastomosis or stoma (ileostomy/colostomy).",
            "Peritoneal Toilet & Closure: Warm saline lavage, place pelvic drain, close fascia with continuous 1-0 PDS."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: Never let the sun rise or set on a complete mechanical intestinal obstruction with suspected strangulation.",
            "JR Pearl 2: Water-soluble contrast study (Gastrografin challenge): If contrast reaches cecum on 24-hour X-ray, adhesive small bowel obstruction will resolve conservatively in >90% of cases.",
            "JR Pearl 3: Always check all hernia orifices (groin, femoral, umbilical, incisional) before diagnosing idiopathic intestinal obstruction!"
        )
    )

    private fun defaultSurgicalGuide(diag: String) = SurgicalGuide(
        diagnosisName = diag.ifBlank { "General Surgical Condition" },
        textbookReferences = listOf(
            "Bailey & Love's Short Practice of Surgery (28th Ed) – Core General Surgery Principles",
            "Sabiston Textbook of Surgery (21st Ed) – Perioperative Management & Surgical Technique",
            "Farquharson's Textbook of Operative General Surgery (10th Ed) – Standard Surgical Approaches"
        ),
        furtherEvaluation = listOf(
            "Complete Clinical History & Physical Examination (Systemic & Local).",
            "Baseline Lab Workup: CBC, LFT, RFT, Electrolytes, Coagulation Profile (PT/INR), Blood Grouping & Cross-matching.",
            "Diagnostic Imaging: Focused USG Abdomen/Pelvis, Digital Radiography, or CECT as per clinical indication.",
            "Pre-Anaesthetic Clearance (PAC): ASA Grading, ECG, CXR, Mallampati Airway Assessment."
        ),
        clinicalScoresAndCriteria = listOf(
            "ASA Physical Status Classification: ASA I (Normal healthy) to ASA V (Moribund patient).",
            "WHO Surgical Safety Checklist: Sign In (before induction), Time Out (before incision), Sign Out (before patient leaves OR)."
        ),
        operativeSteps = listOf(
            "Pre-Op Preparation: Informed written consent, NPO status (6-8 hours), surgical site marking.",
            "Anesthesia & Position: Position patient according to surgical exposure requirements with adequate pressure padding.",
            "Asepsis & Draping: Paint surgical site with 10% Povidone-Iodine / Chlorhexidine; drape sterilely.",
            "Surgical Approach: Incise along Langer's skin tension lines for optimal healing and cosmesis.",
            "Hemostasis & Dissection: Gentle tissue handling, electrocautery hemostasis, anatomical plane identification.",
            "Post-Op Documentation: Operative note entry (Findings, Procedure, Drains, Sponge count, Post-op orders)."
        ),
        juniorResidentPearls = listOf(
            "JR Pearl 1: Strict adherence to surgical anatomy and light-touch tissue handling prevents iatrogenic complications.",
            "JR Pearl 2: Always review WHO surgical checklist with the OR team prior to skin incision."
        )
    )
}
