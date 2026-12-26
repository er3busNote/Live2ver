package authentication

import (
	"errors"
	"fmt"
	"strconv"

	"github.com/golang-jwt/jwt/v5"
)

type Principal struct {
	MemberID   string
	MemberUUID string
	Nickname   string
}

type Verifier struct {
	secret []byte
}

func NewVerifier(secret string) *Verifier {
	return &Verifier{secret: []byte(secret)}
}

func (v *Verifier) VerifyAccessToken(tokenString string) (*Principal, error) {
	if tokenString == "" {
		return nil, errors.New("missing token")
	}
	token, err := jwt.Parse(tokenString, func(t *jwt.Token) (any, error) {
		if _, ok := t.Method.(*jwt.SigningMethodHMAC); !ok {
			return nil, fmt.Errorf("unexpected signing method: %v", t.Header["alg"])
		}
		return v.secret, nil
	})
	if err != nil || !token.Valid {
		return nil, errors.New("invalid or expired token")
	}
	claims, ok := token.Claims.(jwt.MapClaims)
	if !ok {
		return nil, errors.New("invalid claims")
	}
	if tt, _ := claims["tokenType"].(string); tt != "ACCESS" {
		return nil, errors.New("token is not an access token")
	}
	var memberID string
	switch val := claims["memberId"].(type) {
	case float64:
		memberID = strconv.FormatInt(int64(val), 10)
	case string:
		memberID = val
	default:
		return nil, errors.New("missing memberId claim")
	}
	sub, _ := claims["sub"].(string)
	nick, _ := claims["nickname"].(string)
	return &Principal{
		MemberID:   memberID,
		MemberUUID: sub,
		Nickname:   nick,
	}, nil
}
