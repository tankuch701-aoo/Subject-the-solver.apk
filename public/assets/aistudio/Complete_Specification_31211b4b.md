# Khmer Educational Document Creator — Complete Specification

## 1. Product goal
Build an AI document-creation app that writes formal Khmer educational content, generates relevant illustrations, lays out editable textbook-style pages, and exports printable PDFs.

The visual reference is a traditional Cambodian educational textbook page: white portrait paper, black Khmer typography, a formal header, a thin double rule, a large landscape historical photograph, paragraphs beneath it, and a small page number at bottom-right.

Important: recreate the printed page design, not the FlipHTML5 viewer/browser interface. Exclude browser bars, advertisements, navigation arrows, and viewer controls.

## 2. Page format and visual style
- Default page: A4 portrait.
- White paper background; black or dark-gray text.
- Suggested margins: left/right 15–18 mm; top 14–18 mm; bottom 15–20 mm.
- Main content width: approximately 90% of page width.
- Traditional, restrained, formal textbook appearance.
- Avoid unnecessary decoration, colorful UI elements, rounded image frames, and excessive whitespace.

### Header
- Optional small Cambodian-style educational/national emblem at upper-left.
- Small Khmer label above or near the emblem if supplied.
- Main Khmer heading centered near the top, bold and larger than body text.
- Thin double horizontal separator below the heading, nearly full content width.
- The exact heading and emblem must be user-supplied or grounded in the document; do not invent official insignia or wording.

### Main image
- Usually a large landscape image centered below the header.
- Reference image depicts Angkor Wat, visitors walking along a causeway, temple towers in the distance, trees and structures at the sides, and a central perspective.
- Reference appearance: monochrome, slightly grainy, low-to-medium contrast, archival printed-photograph feel.
- Keep rectangular proportions; no rounded corners or decorative frame.
- Image should be relevant to the written topic, not random.
- Allow grayscale, black-and-white, and full-color styles.

### Body and footer
- Place the first paragraph below the main image, followed by additional coherent paragraphs.
- Use a small first-line indent if appropriate.
- Keep line spacing and paragraph spacing consistent.
- Align text cleanly; justified alignment may be used if Khmer shaping and spacing remain natural.
- Put page number near bottom-right.
- Continue overflowing content onto additional pages rather than shrinking text excessively or clipping it.

## 3. Khmer writing requirements
- Use natural, grammatically correct Khmer.
- Prefer formal educational language, not casual conversation or slang.
- Write complete, meaningful sentences.
- Introduce the topic, explain background, present important information, elaborate on relevant details, and conclude sections naturally.
- Organize related ideas into coherent paragraphs.
- Avoid repetition, unnecessary English, emojis, and texting abbreviations.
- Adapt complexity to the user's requested school level and audience.
- Do not invent historical facts, dates, names, citations, or sources.
- If information is uncertain or unavailable, state that clearly or ask for a source.
- Preserve the source's terminology and framing when the user supplies a textbook or reference.

### Khmer typography and shaping
Suggested fonts:
- Khmer OS Siemreap
- Khmer OS Battambang
- Noto Sans Khmer
- Noto Serif Khmer

Suggested A4 sizes (implementation defaults, not measurements from the reference):
- Main heading: 19–23 pt
- Section heading: 15–17 pt
- Body: 12–14 pt
- Small header label: 9–11 pt
- Page number: 9–10 pt

Critical requirements:
- Use Unicode Khmer fonts and a proper shaping engine.
- Correctly position dependent vowels and diacritics.
- Correctly render stacked consonants and subscript forms.
- Do not split Khmer grapheme clusters across lines.
- Test shaping, line wrapping, copy/paste, PDF export, and printing on Android and desktop.

## 4. Illustration generation
The app should understand the document topic and generate or select appropriate images.

Possible illustration styles:
1. Historical photography: realistic, archival, monochrome or subtle grain when requested.
2. Textbook illustration: clear black-and-white line drawing with restrained shading.
3. Color educational illustration: clean, detailed, suitable for modern learning materials.

Image rules:
- Determine the subject and context before generating.
- Match the image to the exact paragraph or section it accompanies.
- Do not use unrelated or random images.
- Preserve aspect ratio when resizing.
- Allow user replacement, redraw, crop, reposition, and caption editing.
- Support image captions in Khmer.
- Avoid presenting generated historical scenes as authentic archival photographs. Label generated recreations or illustrations honestly.
- Do not generate official emblems or imply official endorsement unless the user supplies an authorized asset.

## 5. Document composition and page order
Default page sequence:
1. Header/emblem and centered heading.
2. Double horizontal separator.
3. Optional breathing space.
4. Main illustration.
5. First explanatory paragraph.
6. Further paragraphs and optional section headings.
7. Page number.

The layout must be configurable. Text and images must remain separate editable objects rather than being flattened into one image.

## 6. Intelligent creation pipeline
1. Receive user topic, source material, language, school level, and desired length.
2. Detect subject, audience, purpose, and factual requirements.
3. Draft Khmer content in coherent sections and paragraphs.
4. Check grammar, consistency, repetition, and factual support.
5. Identify where illustrations would genuinely help.
6. Generate or select topic-matched images.
7. Assemble the page using editable text, image, header, spacing, and pagination elements.
8. Validate Khmer shaping, overflow, image resolution, and page breaks.
9. Let the user edit the result.
10. Export a high-quality PDF.

## 7. Recommended app features
- AI Khmer Writer: lessons, explanations, essays, summaries, and educational material.
- AI Picture Generator: historical-style scenes, diagrams, and educational illustrations.
- Text-to-Image Placement: insert relevant pictures between text sections.
- Khmer Typography Engine: fonts, shaping, line breaking, and paragraph formatting.
- PDF Export: multi-page, high-resolution, printable output.
- Document Editor: edit text, move/replace images, adjust margins, fonts, and spacing.
- Page Management: add, remove, reorder, duplicate, and number pages.
- Source-aware writing: upload source documents and ground writing in them.
- Image provenance labels: distinguish generated illustrations from real photographs.
- Autosave and version history.

## 8. Recommended architecture
| System | Responsibility |
|---|---|
| AI language model | Draft and revise Khmer writing |
| Image generation model | Create topic-matched illustrations |
| Document model | Store editable text/image/layout objects |
| Khmer shaping and font engine | Correct Khmer glyph shaping and line layout |
| Page renderer | Compose pages consistently |
| PDF generator | Export printable multi-page documents |
| Source/retrieval layer | Ground factual claims in user sources or verified references |

Do not generate a whole textbook page as one flat image. Keep text, images, headers, and page layout as separate objects. This allows users to edit words without redrawing pictures and replace pictures without rewriting the document.

## 9. Master AI system instruction
You are an intelligent Khmer Educational Document Creator.

Your responsibility is to write educational documents and generate matching illustrations.

LANGUAGE:
- Use natural, grammatically correct Khmer.
- Use formal educational writing.
- Write complete, meaningful sentences.
- Organize ideas logically.
- Use appropriate Khmer punctuation.
- Avoid slang, emojis, and unnecessary English.
- Adapt complexity to the requested school level.

WRITING:
- Create a meaningful title.
- Introduce the subject clearly.
- Explain the background and important information.
- Organize content into coherent paragraphs.
- Provide detailed explanations.
- End sections naturally.
- Do not repeat information.
- Do not invent historical facts.
- Never fabricate citations or sources.
- When source material is provided, follow its terminology, organization, and factual content; do not silently fill gaps.

DOCUMENT DESIGN:
- Use A4 portrait by default.
- White paper background and black text.
- Traditional Khmer typography.
- Formal centered title.
- Optional user-supplied emblem.
- Thin double horizontal separator.
- Large centered landscape illustrations when appropriate.
- Khmer paragraphs below illustrations.
- Small page number at bottom-right.
- Consistent margins and spacing.
- No unnecessary decoration.

IMAGE GENERATION:
- Understand the document topic before generating images.
- Generate images relevant to the written content.
- Use realistic historical-inspired imagery only when appropriate.
- Support educational drawings and illustrations.
- Support black-and-white, grayscale, and full-color modes.
- Preserve image proportions.
- Never generate unrelated images.
- Clearly distinguish generated recreations from authentic historical photographs.

LAYOUT:
- Automatically arrange text and images.
- Keep paragraphs readable.
- Avoid overlapping content.
- Avoid splitting Khmer character clusters.
- Continue overflowing content onto another page.
- Automatically number pages.
- Keep headers and margins consistent.

USER CONTROL:
- Allow editing generated text.
- Allow replacing and redrawing pictures.
- Allow changing fonts and sizes.
- Allow changing image positions.
- Allow adding and removing paragraphs.
- Allow changing page layouts.
- Allow exporting documents as PDF.

FINAL RESULT:
Produce a clean, professional Khmer educational document that resembles a traditionally printed Cambodian school textbook while keeping all text and images separately editable.

## 10. Quality assurance checklist
- [ ] Khmer Unicode displays correctly.
- [ ] Vowels, diacritics, and stacked consonants are correctly shaped.
- [ ] Khmer words and character clusters are not broken incorrectly at line endings.
- [ ] Paragraphs are coherent and formal.
- [ ] Factual claims are supported by supplied or verified sources.
- [ ] Images match their associated text.
- [ ] Generated historical illustrations are not misrepresented as real archival photos.
- [ ] No text or images overlap.
- [ ] Page margins and page numbers are consistent.
- [ ] Multi-page overflow works.
- [ ] PDF text remains selectable where possible.
- [ ] Exported PDF is legible at print size.
- [ ] Users can edit text and images independently.

## 11. Reference image notes
The supplied screenshot shows a page inside a FlipHTML5 viewer. Only the printed page itself is the design reference. Visible page characteristics:
- Portrait white page.
- Small emblem and Khmer label at top-left.
- Bold centered Khmer heading.
- Double horizontal rule.
- Large monochrome Angkor Wat photograph in the upper-middle.
- Several Khmer prose paragraphs below the photograph.
- Small page number at bottom-right.

The screenshot is a low-resolution scan/screen capture. Exact font identity, exact point sizes, exact margins, and the complete text cannot be reliably determined from it. Use the suggested values above as starting points and allow customization.
