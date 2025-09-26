# FitLog App - Color Usage Guide

## Overview
This document provides a comprehensive guide to all colors used in the FitLog Android application, organized by usage and context.

## Color Categories

### 1. PRIMARY BRAND COLORS
- **#C75A5A** - Primary Red (Main brand color)
  - Used for: Headers, primary buttons, brand elements
  - Usage: `android:background="#C75A5A"`, `app:cardBackgroundColor="#C75A5A"`
  
- **#B84C4C** - Primary Red Dark (Darker variant)
  - Used for: Progress bar backgrounds, darker elements
  - Usage: `android:progressBackgroundTint="#B84C4C"`
  
- **#D75B5B** - Primary Red Light (Lighter variant)
  - Used for: Secondary buttons, lighter brand elements
  - Usage: `android:backgroundTint="#D75B5B"`

### 2. BACKGROUND COLORS
- **#171616** - Dark Background
  - Used for: Main app background, splash screen
  - Usage: `android:background="#171616"`
  
- **#FFFFFFFF** - White Background
  - Used for: Content pages, dialogs, cards
  - Usage: `android:background="@android:color/white"`
  
- **#E0E0E0** - Light Gray Background
  - Used for: Input fields, dividers, secondary backgrounds
  - Usage: `android:background="#E0E0E0"`
  
- **#EFEFEF** - Very Light Gray Background
  - Used for: Subtle backgrounds, input field backgrounds
  - Usage: `android:backgroundTint="#EFEFEF"`

### 3. TEXT COLORS
- **#FF000000** - Black Text
  - Used for: Main content text, primary text
  - Usage: `android:textColor="@android:color/black"`
  
- **#FFFFFFFF** - White Text
  - Used for: Text on dark/red backgrounds
  - Usage: `android:textColor="@android:color/white"`
  
- **#F6F3F3** - Light Cream Text
  - Used for: Splash screen text
  - Usage: `android:textColor="#F6F3F3"`
  
- **#222222** - Dark Gray Text
  - Used for: Secondary headings, important labels
  - Usage: `android:textColor="#222222"`
  
- **#444444** - Medium Gray Text
  - Used for: Secondary text, form labels
  - Usage: `android:textColor="#444444"`
  
- **#555555** - Light Gray Text
  - Used for: Placeholder text, less important labels
  - Usage: `android:textColor="#555555"`
  
- **#666666** - Lighter Gray Text
  - Used for: Nutrition labels, secondary information
  - Usage: `android:textColor="#666666"`
  
- **#777777** - Lightest Gray Text
  - Used for: Descriptions, tertiary information
  - Usage: `android:textColor="#777777"`
  
- **#999999** - Muted Gray Text
  - Used for: Empty state messages, disabled text
  - Usage: `android:textColor="#999999"`

### 4. BUTTON COLORS
- **#C75A5A** - Primary Button Background
  - Used for: Main action buttons, primary CTAs
  - Usage: `android:backgroundTint="#C75A5A"`
  
- **#FFFFFFFF** - Button Text (White)
  - Used for: Text on colored buttons
  - Usage: `android:textColor="@android:color/white"`

### 5. CARD COLORS
- **#C75A5A** - Card Background (Red)
  - Used for: Header cards, primary cards
  - Usage: `app:cardBackgroundColor="#C75A5A"`
  
- **#FFFFFFFF** - Card Background (White)
  - Used for: Content cards, dialog cards
  - Usage: `app:cardBackgroundColor="#FFFFFFFF"`

### 6. DIALOG COLORS
- **#FFFFFFFF** - Dialog Background
  - Used for: Dialog boxes, popup backgrounds
  - Usage: `android:color="@android:color/white"`
  
- **#E0E0E0** - Dialog Border
  - Used for: Dialog borders, input field borders
  - Usage: `android:color="#E0E0E0"`

## Layout-Specific Color Usage

### Dashboard Fragment
- Header: `#C75A5A` background + white text
- Cards: White background + black text
- Progress bars: `#B84C4C` background
- Buttons: `#C75A5A` background + white text

### Insights Fragment
- Header: `#C75A5A` background + white text
- Content: White background + black text
- Empty state: `#999999` text color

### Profile Fragment
- Header: `#C75A5A` background + white text
- Input fields: `#E0E0E0` background
- Buttons: `#C75A5A` background + white text

### Exercise Fragment
- Header: `#C75A5A` background + white text
- Content: White background + black text

### Main Activity
- Background: `#171616` (dark theme)
- Navigation: Default Material Design colors

### Splash Screen
- Background: `#171616`
- Text: `#F6F3F3` (light cream)

## Best Practices

1. **Consistency**: Always use the same color for the same purpose across the app
2. **Accessibility**: Ensure sufficient contrast between text and background colors
3. **Brand Identity**: Use primary red (#C75A5A) for all brand elements
4. **Hierarchy**: Use darker colors for primary text, lighter colors for secondary text
5. **Dark Theme**: The app uses a dark main background (#171616) with white content areas

## Color References in Code

### XML Layout Files
```xml
<!-- Primary brand color -->
android:background="#C75A5A"
app:cardBackgroundColor="#C75A5A"
android:backgroundTint="#C75A5A"

<!-- Text colors -->
android:textColor="@android:color/white"
android:textColor="@android:color/black"
android:textColor="#666666"

<!-- Background colors -->
android:background="#171616"
android:background="@android:color/white"
android:background="#E0E0E0"
```

### Programmatic Usage
```kotlin
// In Kotlin code, you can reference colors using:
context.getColor(R.color.primary_red)
ContextCompat.getColor(context, R.color.primary_red)
```

## File Locations
- Main colors file: `app/src/main/res/values/colors.xml`
- Comprehensive colors: `app/src/main/res/values/colors_comprehensive.xml`
- This guide: `docs/colors_usage_guide.md`
- Quick reference: `docs/colors_quick_reference.txt`
