#version 330 core

layout (location = 0) in vec2 aPosition;

uniform vec2 uFramebufferSize;
uniform vec4 uBounds;
uniform vec4 uTextureBounds;

out vec2 pTexturePosition;

void main() {
    vec2 pixelPosition = uBounds.xy + aPosition * uBounds.zw;
    vec2 normalizedPosition = pixelPosition / uFramebufferSize;
    gl_Position = vec4(normalizedPosition.x * 2.0 - 1.0, 1.0 - normalizedPosition.y * 2.0, 0.0, 1.0);

    pTexturePosition = uTextureBounds.xy + vec2(aPosition.x, 1.0 - aPosition.y) * uTextureBounds.zw;
}
