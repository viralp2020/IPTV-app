# IPTV App

A simple IPTV application for streaming live channels and video-on-demand content.

## Features

- Live TV channel streaming
- Electronic Program Guide (EPG)
- Video on demand (VOD)
- Channel favorites and categories
- Responsive design for mobile and desktop

## Getting Started

### Prerequisites

- A modern web browser
- An IPTV playlist (M3U URL or file)

### Installation

1. Clone this repository:
   ```bash
   git clone https://github.com/viralp2020/IPTV-app.git
   cd IPTV-app
   ```

2. Open `index.html` in your browser, or serve it with a local server:
   ```bash
   python3 -m http.server 8000
   ```
   Then visit `http://localhost:8000`

3. Add your M3U playlist URL in the settings panel to load channels.

## Project Structure

```
IPTV-app/
├── index.html        # Main application UI
├── style.css         # Styling
├── app.js            # Application logic
├── playlist.m3u      # Sample IPTV playlist
└── README.md         # This file
```

## License

MIT

---

Built by Viral Patel
