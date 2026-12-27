#version 330 core

#define RENDER_MODE_COLORED 0
#define RENDER_MODE_TEXTURED 1
#define RENDER_MODE_MIXED 2
#define RENDER_MODE_ALPHA_MASKED 3

in vec2 pTexturePosition;

uniform vec4 uColor;
uniform sampler2D uTexture;
uniform int uRenderMode;

out vec4 oFragColor;

void main() {
    switch (uRenderMode) {
        case RENDER_MODE_COLORED:
            oFragColor = uColor;
            break;

        case RENDER_MODE_TEXTURED:
            oFragColor = texture(uTexture, pTexturePosition);
            break;

        case RENDER_MODE_MIXED:
            vec4 texColor = texture(uTexture, pTexturePosition);
            oFragColor = texColor * uColor;
            break;

        case RENDER_MODE_ALPHA_MASKED:
            float coverage = texture(uTexture, pTexturePosition).r;
            oFragColor = vec4(uColor.rgb, uColor.a * coverage);
            break;

        default:
            oFragColor = vec4(0.0, 0.0, 0.0, 1.0);
            break;
    }
}
