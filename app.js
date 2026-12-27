// IPTV App - Application Logic

class IPTVApp {
    constructor() {
        this.channels = [];
        this.currentChannel = null;
        this.player = document.getElementById('player');
        this.channelList = document.getElementById('channel-list');
        this.channelTitle = document.getElementById('channel-title');
        this.channelDescription = document.getElementById('channel-description');
        this.playlistUrlInput = document.getElementById('playlist-url');
        this.loadBtn = document.getElementById('load-playlist');

        this.init();
    }

    init() {
        this.loadBtn.addEventListener('click', () => this.loadPlaylist(this.playlistUrlInput.value));
        this.playlistUrlInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.loadPlaylist(this.playlistUrlInput.value);
        });
    }

    async loadPlaylist(url) {
        if (!url) {
            alert('Please enter an M3U playlist URL');
            return;
        }

        try {
            const response = await fetch(url);
            const text = await response.text();
            this.channels = this.parseM3U(text);
            this.renderChannels();
            if (this.channels.length > 0) {
                this.selectChannel(0);
            }
        } catch (error) {
            console.error('Failed to load playlist:', error);
            alert('Failed to load playlist. Please check the URL and try again.');
        }
    }

    parseM3U(text) {
        const lines = text.split('\n');
        const channels = [];
        let current = {};

        for (let i = 0; i < lines.length; i++) {
            const line = lines[i].trim();

            if (line.startsWith('#EXTINF:')) {
                const info = line.substring(8);
                const tvgNameMatch = info.match(/tvg-name="([^"]*)"/);
                const tvgLogoMatch = info.match(/tvg-logo="([^"]*)"/);
                const groupMatch = info.match(/group-title="([^"]*)"/);

                current = {
                    name: tvgNameMatch ? tvgNameMatch[1] : info.split(',').pop().trim(),
                    logo: tvgLogoMatch ? tvgLogoMatch[1] : '',
                    group: groupMatch ? groupMatch[1] : 'General',
                    url: '',
                    description: info
                };
            } else if (line && !line.startsWith('#') && current.name) {
                current.url = line;
                channels.push({ ...current });
                current = {};
            }
        }

        return channels;
    }

    renderChannels() {
        this.channelList.innerHTML = '';

        if (this.channels.length === 0) {
            this.channelList.innerHTML = '<div class="empty-state">No channels found in playlist.</div>';
            return;
        }

        this.channels.forEach((channel, index) => {
            const el = document.createElement('div');
            el.className = `channel-item ${index === 0 ? 'active' : ''}`;
            el.innerHTML = `<strong>${channel.name}</strong>`;
            el.addEventListener('click', () => this.selectChannel(index));
            this.channelList.appendChild(el);
        });
    }

    selectChannel(index) {
        const channel = this.channels[index];
        if (!channel) return;

        this.currentChannel = channel;
        this.channelTitle.textContent = channel.name;
        this.channelDescription.textContent = channel.description || 'Live TV Channel';
        this.player.src = channel.url;
        this.player.play().catch(e => console.warn('Autoplay blocked:', e));

        const items = this.channelList.querySelectorAll('.channel-item');
        items.forEach((item, i) => {
            item.classList.toggle('active', i === index);
        });
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new IPTVApp();
});
