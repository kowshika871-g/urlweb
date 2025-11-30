# Question Import Format Examples

## Text Format (.txt)

```
Q: What is the capital of France?
Type: MULTIPLE_CHOICE
Topic: Geography
Difficulty: EASY
Points: 5
A) London
B) Paris
C) Berlin
D) Madrid
Answer: Paris

Q: Explain the concept of polymorphism in OOP
Type: TEXT
Topic: Programming
Difficulty: MEDIUM
Points: 15

Q: What does HTTP stand for?
Type: MULTIPLE_CHOICE
Topic: Networking
Difficulty: EASY
Points: 5
A) HyperText Transfer Protocol
B) High Transfer Text Protocol
C) HyperText Transmission Protocol
D) High Text Transfer Protocol
Answer: HyperText Transfer Protocol
```

## CSV Format (.csv)

```csv
type,topic,difficulty,content,options,correctAnswer,points,orderNum
MULTIPLE_CHOICE,Geography,EASY,"What is the capital of France?","London|Paris|Berlin|Madrid",Paris,5,1
TEXT,Programming,MEDIUM,"Explain the concept of polymorphism in OOP",,, 15,2
MULTIPLE_CHOICE,Networking,EASY,"What does HTTP stand for?","HyperText Transfer Protocol|High Transfer Text Protocol|HyperText Transmission Protocol|High Text Transfer Protocol",HyperText Transfer Protocol,5,3
```

## JSON Format (.json)

```json
{
  "questions": [
    {
      "type": "MULTIPLE_CHOICE",
      "topic": "Geography",
      "difficulty": "EASY",
      "content": "What is the capital of France?",
      "options": ["London", "Paris", "Berlin", "Madrid"],
      "correctAnswer": "Paris",
      "points": 5,
      "orderNum": 1
    },
    {
      "type": "TEXT",
      "topic": "Programming",
      "difficulty": "MEDIUM",
      "content": "Explain the concept of polymorphism in OOP",
      "points": 15,
      "orderNum": 2
    },
    {
      "type": "MULTIPLE_CHOICE",
      "topic": "Networking",
      "difficulty": "EASY",
      "content": "What does HTTP stand for?",
      "options": [
        "HyperText Transfer Protocol",
        "High Transfer Text Protocol",
        "HyperText Transmission Protocol",
        "High Text Transfer Protocol"
      ],
      "correctAnswer": "HyperText Transfer Protocol",
      "points": 5,
      "orderNum": 3
    }
  ]
}
```

## Field Descriptions

- **type**: MULTIPLE_CHOICE or TEXT
- **topic**: Category/subject of the question
- **difficulty**: EASY, MEDIUM, or HARD
- **content**: The question text
- **options**: Array of answer choices (for MULTIPLE_CHOICE only)
- **correctAnswer**: The correct answer (for MULTIPLE_CHOICE only)
- **points**: Points awarded for correct answer
- **orderNum**: Display order in the exam (optional, auto-assigned if not provided)

## Notes

- For TEXT format, each question starts with "Q:" or "Question:"
- Options in TEXT format use A), B), C), D) or 1), 2), 3), 4)
- CSV format uses pipe (|) to separate multiple options
- All formats support both MULTIPLE_CHOICE and TEXT question types
- If points or orderNum are not specified, defaults will be used (10 points, sequential order)
