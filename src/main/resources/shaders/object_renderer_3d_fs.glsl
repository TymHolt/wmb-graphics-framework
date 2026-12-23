#version 330 core

in vec2 pTextureUV;
in vec3 pNormal;

uniform bool uAmbientLightEnabled;
uniform vec3 uAmbientLightColor;
uniform float uAmbientLightIntensity;

uniform bool uDirectionalLightEnabled;
uniform vec3 uLightDirection;
uniform vec3 uLightColor;
uniform float uLightIntensity;
uniform vec4 uColor;
uniform sampler2D uTexture;
uniform float uColorMixFactor;
uniform int uRenderMode;

out vec4 oFragColor;

void main() {
    vec4 albedoColor = vec4(0.0, 0.0, 0.0, 1.0);
    switch (uRenderMode) {
        case 0: // COLORED
            albedoColor = uColor;
            break;

        case 1: // TEXTURED
            albedoColor = texture(uTexture, pTextureUV);
            break;

        case 2: // MIXED
            vec4 texColor = texture(uTexture, pTextureUV);
            albedoColor = (1.0 - uColorMixFactor) * texColor + uColorMixFactor * uColor;
            break;
    }

    vec3 lighting = vec3(0.0);
    if (uAmbientLightEnabled)
        lighting += uAmbientLightColor * uAmbientLightIntensity;

    if (uDirectionalLightEnabled) {
        float diffuseFactor = max(-dot(normalize(pNormal), normalize(uLightDirection)), 0.0);
        lighting += uLightColor * uLightIntensity * diffuseFactor;
    }

    oFragColor = vec4(albedoColor.rgb * clamp(lighting, 0.0, 1.0), albedoColor.a);
}
