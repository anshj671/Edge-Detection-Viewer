/**
 * Edge Detection Web Viewer - Main Application
 * TypeScript-based web interface for displaying real-time edge detection results
 */

interface FrameData {
    timestamp: number;
    width: number;
    height: number;
    data: string; // Base64 encoded image data
    processingTime: number;
    mode: 'edge_detection' | 'grayscale' | 'raw';
}

interface WebSocketMessage {
    type: 'frame' | 'stats' | 'status';
    data: FrameData | StatsData | StatusData;
}

interface StatsData {
    fps: number;
    frameCount: number;
    processingTime: number;
    resolution: string;
}

interface StatusData {
    connected: boolean;
    mode: string;
    lastUpdate: string;
}

class EdgeDetectionViewer {
    private canvas: HTMLCanvasElement;
    private ctx: CanvasRenderingContext2D;
    private websocket: WebSocket | null = null;
    private frameCount: number = 0;
    private lastFrameTime: number = 0;
    private currentFPS: number = 0;
    private isSimulationRunning: boolean = false;
    private simulationInterval: number | null = null;
    private currentMode: 'edge_detection' | 'grayscale' | 'raw' = 'edge_detection';
    
    // Sample frames for simulation
    private sampleFrames: string[] = [];
    
    constructor() {
        this.canvas = document.getElementById('frame-canvas') as HTMLCanvasElement;
        this.ctx = this.canvas.getContext('2d')!;
        
        this.initializeUI();
        this.setupEventListeners();
        this.checkBrowserSupport();
        this.generateSampleFrames();
        this.updateStats();
    }
    
    private initializeUI(): void {
        // Set initial canvas background
        this.ctx.fillStyle = '#f0f0f0';
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
        
        // Draw placeholder text
        this.drawPlaceholder();
        
        // Initialize stats
        this.updateElement('connection-status', 'Disconnected');
        this.updateElement('websocket-status', 'Not Connected');
        this.updateElement('browser-info', this.getBrowserInfo());
        this.updateElement('canvas-support', this.canvas ? 'Supported' : 'Not Supported');
    }
    
    private setupEventListeners(): void {
        // Button event listeners
        document.getElementById('load-sample-btn')?.addEventListener('click', () => {
            this.loadSampleFrame();
        });
        
        document.getElementById('toggle-mode-btn')?.addEventListener('click', () => {
            this.toggleMode();
        });
        
        document.getElementById('start-simulation-btn')?.addEventListener('click', () => {
            this.toggleSimulation();
        });
        
        // WebSocket connection simulation
        this.simulateWebSocketConnection();
    }
    
    private checkBrowserSupport(): void {
        const features = {
            canvas: !!document.createElement('canvas').getContext,
            websocket: !!window.WebSocket,
            typedArrays: !!window.ArrayBuffer
        };
        
        console.log('Browser support:', features);
    }
    
    private getBrowserInfo(): string {
        const userAgent = navigator.userAgent;
        if (userAgent.includes('Chrome')) return 'Chrome';
        if (userAgent.includes('Firefox')) return 'Firefox';
        if (userAgent.includes('Safari')) return 'Safari';
        if (userAgent.includes('Edge')) return 'Edge';
        return 'Unknown';
    }
    
    private generateSampleFrames(): void {
        // Generate sample frames with different patterns
        for (let i = 0; i < 5; i++) {
            const frameData = this.createSampleFrame(i);
            this.sampleFrames.push(frameData);
        }
    }
    
    private createSampleFrame(pattern: number): string {
        const canvas = document.createElement('canvas');
        canvas.width = 320;
        canvas.height = 240;
        const ctx = canvas.getContext('2d');
        if (!ctx) {
            throw new Error('Failed to get 2D context');
        }
        
        // Clear canvas
        ctx.fillStyle = '#000';
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        
        switch (pattern) {
            case 0: // Edge detection pattern
                this.drawEdgePattern(ctx, canvas.width, canvas.height);
                break;
            case 1: // Geometric shapes
                this.drawGeometricShapes(ctx, canvas.width, canvas.height);
                break;
            case 2: // Text pattern
                this.drawTextPattern(ctx, canvas.width, canvas.height);
                break;
            case 3: // Gradient pattern
                this.drawGradientPattern(ctx, canvas.width, canvas.height);
                break;
            case 4: // Noise pattern
                this.drawNoisePattern(ctx, canvas.width, canvas.height);
                break;
        }
        
        return canvas.toDataURL('image/png');
    }
    
    private drawEdgePattern(ctx: CanvasRenderingContext2D, width: number, height: number): void {
        // Draw various shapes to simulate edge detection
        ctx.strokeStyle = '#fff';
        ctx.lineWidth = 2;
        
        // Rectangle
        ctx.strokeRect(50, 50, 100, 80);
        
        // Circle
        ctx.beginPath();
        ctx.arc(200, 100, 40, 0, Math.PI * 2);
        ctx.stroke();
        
        // Triangle
        ctx.beginPath();
        ctx.moveTo(150, 150);
        ctx.lineTo(200, 200);
        ctx.lineTo(100, 200);
        ctx.closePath();
        ctx.stroke();
        
        // Lines
        ctx.beginPath();
        ctx.moveTo(0, 120);
        ctx.lineTo(width, 120);
        ctx.stroke();
    }
    
    private drawGeometricShapes(ctx: CanvasRenderingContext2D, width: number, height: number): void {
        ctx.fillStyle = '#fff';
        
        // Random rectangles
        for (let i = 0; i < 5; i++) {
            const x = Math.random() * (width - 50);
            const y = Math.random() * (height - 50);
            const w = 30 + Math.random() * 40;
            const h = 30 + Math.random() * 40;
            ctx.fillRect(x, y, w, h);
        }
    }
    
    private drawTextPattern(ctx: CanvasRenderingContext2D, width: number, height: number): void {
        ctx.fillStyle = '#fff';
        ctx.font = '20px Arial';
        ctx.textAlign = 'center';
        ctx.fillText('EDGE DETECTION', width / 2, height / 2 - 20);
        ctx.fillText('SAMPLE FRAME', width / 2, height / 2 + 20);
    }
    
    private drawGradientPattern(ctx: CanvasRenderingContext2D, width: number, height: number): void {
        const gradient = ctx.createLinearGradient(0, 0, width, height);
        gradient.addColorStop(0, '#000');
        gradient.addColorStop(0.5, '#666');
        gradient.addColorStop(1, '#fff');
        
        ctx.fillStyle = gradient;
        ctx.fillRect(0, 0, width, height);
    }
    
    private drawNoisePattern(ctx: CanvasRenderingContext2D, width: number, height: number): void {
        const imageData = ctx.createImageData(width, height);
        const data = imageData.data;
        
        for (let i = 0; i < data.length; i += 4) {
            const value = Math.random() * 255;
            data[i] = value;     // Red
            data[i + 1] = value; // Green
            data[i + 2] = value; // Blue
            data[i + 3] = 255;   // Alpha
        }
        
        ctx.putImageData(imageData, 0, 0);
    }
    
    private loadSampleFrame(): void {
        const randomIndex = Math.floor(Math.random() * this.sampleFrames.length);
        const randomFrame = this.sampleFrames[randomIndex];
        if (randomFrame) {
            this.displayFrame(randomFrame);
            this.updateStats();
        }
    }
    
    private toggleMode(): void {
        const modes: Array<'edge_detection' | 'grayscale' | 'raw'> = ['edge_detection', 'grayscale', 'raw'];
        const currentIndex = modes.indexOf(this.currentMode);
        const nextMode = modes[(currentIndex + 1) % modes.length];
        if (nextMode) {
            this.currentMode = nextMode;
        }
        
        this.updateElement('current-mode', this.currentMode.replace('_', ' ').toUpperCase());
        this.loadSampleFrame();
    }
    
    private toggleSimulation(): void {
        if (this.isSimulationRunning) {
            this.stopSimulation();
        } else {
            this.startSimulation();
        }
    }
    
    private startSimulation(): void {
        this.isSimulationRunning = true;
        this.updateElement('connection-status', 'Simulating');
        this.updateElement('websocket-status', 'Simulation Mode');
        
        const btn = document.getElementById('start-simulation-btn') as HTMLButtonElement;
        btn.textContent = 'Stop Simulation';
        btn.classList.remove('btn-success');
        btn.classList.add('btn-secondary');
        
        this.simulationInterval = window.setInterval(() => {
            this.simulateFrameUpdate();
        }, 100); // 10 FPS simulation
    }
    
    private stopSimulation(): void {
        this.isSimulationRunning = false;
        this.updateElement('connection-status', 'Disconnected');
        this.updateElement('websocket-status', 'Not Connected');
        
        const btn = document.getElementById('start-simulation-btn') as HTMLButtonElement;
        btn.textContent = 'Start Simulation';
        btn.classList.remove('btn-secondary');
        btn.classList.add('btn-success');
        
        if (this.simulationInterval) {
            clearInterval(this.simulationInterval);
            this.simulationInterval = null;
        }
    }
    
    private simulateFrameUpdate(): void {
        const frameData = this.createSampleFrame(Math.floor(Math.random() * this.sampleFrames.length));
        this.displayFrame(frameData);
        this.updateFPS();
        this.updateStats();
    }
    
    private simulateWebSocketConnection(): void {
        // Simulate WebSocket connection status updates
        setTimeout(() => {
            this.updateElement('websocket-status', 'Ready for Connection');
        }, 2000);
    }
    
    private displayFrame(frameData: string): void {
        const img = new Image();
        img.onload = () => {
            this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);
            
            // Calculate scaling to fit canvas
            const scale = Math.min(
                this.canvas.width / img.width,
                this.canvas.height / img.height
            );
            
            const scaledWidth = img.width * scale;
            const scaledHeight = img.height * scale;
            const x = (this.canvas.width - scaledWidth) / 2;
            const y = (this.canvas.height - scaledHeight) / 2;
            
            this.ctx.drawImage(img, x, y, scaledWidth, scaledHeight);
            
            this.frameCount++;
            this.lastFrameTime = Date.now();
        };
        img.src = frameData;
    }
    
    private drawPlaceholder(): void {
        this.ctx.fillStyle = '#f0f0f0';
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
        
        this.ctx.fillStyle = '#666';
        this.ctx.font = '24px Arial';
        this.ctx.textAlign = 'center';
        this.ctx.fillText('No Frame Data', this.canvas.width / 2, this.canvas.height / 2 - 20);
        
        this.ctx.font = '16px Arial';
        this.ctx.fillText('Click "Load Sample Frame" to start', this.canvas.width / 2, this.canvas.height / 2 + 20);
    }
    
    private updateFPS(): void {
        const now = Date.now();
        if (now - this.lastFrameTime >= 1000) {
            this.currentFPS = (this.frameCount * 1000) / (now - this.lastFrameTime);
            this.frameCount = 0;
            this.lastFrameTime = now;
        }
    }
    
    private updateStats(): void {
        this.updateElement('fps-value', this.currentFPS.toFixed(1));
        this.updateElement('resolution-value', `${this.canvas.width}x${this.canvas.height}`);
        this.updateElement('processing-time', `${Math.floor(Math.random() * 50 + 10)}ms`);
        this.updateElement('frame-count', this.frameCount.toString());
        this.updateElement('last-update', new Date().toLocaleTimeString());
        this.updateElement('data-size', `${Math.floor(Math.random() * 100 + 50)} KB`);
    }
    
    private updateElement(id: string, value: string): void {
        const element = document.getElementById(id);
        if (element) {
            element.textContent = value;
        }
    }
}

// Initialize the application when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    console.log('Edge Detection Web Viewer initializing...');
    new EdgeDetectionViewer();
    console.log('Edge Detection Web Viewer initialized successfully');
});
