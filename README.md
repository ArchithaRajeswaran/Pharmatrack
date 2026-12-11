**Pharmatrack – AI-Powered Multilingual Healthcare Assistant :**
   Pharmatrack is an AI-powered multilingual healthcare assistant designed to make basic healthcare information and assistance more accessible, particularly for rural communities, elderly individuals, and people facing language and digital-literacy barriers.
    The application combines Natural Language Processing (NLP), machine learning, OCR, voice interaction, and emergency communication to provide users with an integrated healthcare support platform.
    It helps users understand symptoms, interpret laboratory reports, monitor basic health indicators, manage medication reminders, and access emergency assistance.

**Problem Statement**
    Many individuals, particularly in underserved communities, face challenges such as:
- Limited access to healthcare information in their regional languages.
- Difficulty understanding medical terminology and laboratory reports.
- Lack of convenient tools for tracking medicines and appointments.
- Delayed communication during medical emergencies.
- Limited access to digital healthcare services in low-connectivity environments.

**Key Features**

1. AI-Based Symptom Analysis
    - ClinicalBERT-based clinical text understanding and symptom-based disease prediction.
    - LaBSE-based multilingual semantic embeddings for medical query understanding.
    - IndicBERT-based Indic-language text processing.
    - Provides preliminary health guidance and prediction confidence information.

2. Multilingual AI Chatbot
    - LangGraph-based conversational workflows.
    - Supports regional-language healthcare interactions.
    - Vosk-powered speech-to-text interaction.
    - Provides healthcare guidance through conversational interfaces.

3. Laboratory Report Interpretation
    - Upload laboratory reports for automated text extraction.
    - Uses Kolosal OCR API to extract report content.
    - Regex-based extraction of laboratory parameters and values.
    - Rule-based clinical logic to identify abnormal readings.
    - Categorizes results based on reference ranges and severity rules.

4. Health Monitoring Dashboard
    - Camera-based heart-rate monitoring using photoplethysmography (PPG).
    - Heart-rate variability (HRV) calculation.
    - Manual blood pressure and temperature entry.
    - Health score and visual health analytics.
    - Historical health data visualization.

5. Emergency SOS Assistance
    - Three-tap emergency activation mechanism.
    - GPS-based location retrieval.
    - Twilio-powered emergency SMS notifications.
    - Automated voice-call fallback.
    - Emergency contact communication.

6. Medicine and Appointment Reminders
    - Medicine schedule management.
    - Dosage and frequency reminders.
    - Doctor appointment and follow-up reminders.
    - Medication adherence tracking.

7. Healthcare News
    - Integration with News API.
    - Provides access to relevant healthcare and medical news.

Technical Methodologies

1. Clinical text understanding | ClinicalBERT (Symptom-based disease prediction)
2. Semantic understanding | LaBSE (Multilingual semantic embeddings)
3. Indic-language processing | IndicBERT (Regional-language text understanding)
4. Conversational workflow | LangGraph (State management and conditional routing)
5. Voice interaction | Vosk (Speech recognition)
6. Report interpretation | OCR + Regex (Medical text and parameter extraction)
7. Abnormality identification | Rule-based logic (Reference-range comparison and severity classification)
8. Heart monitoring | PPG + Signal Processing (Heart-rate estimation and HRV calculation)

**Technology Stack**

*Frontend*
- Android
- Java
- XML

*Backend*
- Python
- Spring Boot
- REST APIs

*Database*
- MySQL

*AI / NLP*
- ClinicalBERT
- IndicBERT
- LaBSE
- Sentence Transformers
- LangGraph

*Other Integrations*
- Vosk – Speech Recognition
- Kolosal OCR API – Report Text Extraction
- Twilio API – Emergency SMS and Voice Calls
- MPAndroidChart – Health Data Visualization
- News API – Healthcare News
- Render – Model/API Hosting

**System Architecture**

The application follows a modular architecture connecting the Android interface, backend services, AI models, database and external APIs.

                 USER
                   |
                   v
          ANDROID APPLICATION
             (Java + XML)
                   |
                   v
           BACKEND SERVICES
          (Spring Boot / APIs)
                   |
        +----------+-----------+
        |          |           |
        v          v           v
    AI / NLP    MySQL DB   External APIs
        |                           |
    +------------+------+          +------+---------+
    |            |      |          |      |         |
    Clinical   LaBSE LangGraph   Twilio    OCR     API
    BERT   
    |
    v
    Healthcare Guidance,
    Report Understanding and Predictions

### Prerequisites

- Android Studio
- Java Development Kit (JDK)
- Python (for Python-based AI services)
- MySQL Server
- Git

**Team**

Developed as a collaborative healthcare technology project by a team of three members.

**Disclaimer**

Pharmatrack is an educational and healthcare-support project. Its AI-generated predictions and report interpretations are intended for preliminary informational assistance and are not substitutes for professional medical diagnosis, treatment, or emergency medical services.
